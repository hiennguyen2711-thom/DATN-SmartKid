// Worker trung gian giữa app SmartKid và Gemini. Khóa Gemini chỉ tồn tại ở đây (secret).

const KY_NANG = ["CHU", "SO", "MAU", "HINH"];
const AN_TOAN = "Chuyện này bé hãy hỏi bố mẹ nhé! Mình kể chuyện hoặc đố vui nhé?";
const TU_CAM = ["giết", "súng", "tự tử", "ma túy", "khiêu dâm", "sex", "địa chỉ nhà", "số điện thoại"];

const HE_THONG_BAO_CAO = [
  "Bạn là cố vấn học tập cho phụ huynh có con 3–6 tuổi dùng ứng dụng học SmartKid.",
  "Kỹ năng: CHU là chữ cái, SO là số đếm, MAU là màu sắc, HINH là hình khối.",
  "Dựa trên số liệu 7 ngày gần nhất, viết báo cáo bằng tiếng Việt, giọng thân thiện, dễ hiểu, không dùng thuật ngữ.",
  "Không suy đoán thông tin cá nhân của bé, không chẩn đoán, không so sánh với trẻ khác.",
  'Chỉ trả về JSON đúng dạng: {"nhanXet": "...", "diemManh": ["..."], "canCaiThien": ["..."], "goiY": "..."}.',
  "nhanXet tối đa 3 câu; diemManh và canCaiThien mỗi mục tối đa 3 ý ngắn; goiY là một hoạt động cụ thể phụ huynh làm cùng bé tuần tới.",
  "Không thêm chữ nào ngoài JSON.",
].join(" ");

const HE_THONG_TRO_LY = [
  "Bạn là trợ lý vui vẻ của ứng dụng học SmartKid, nói chuyện với bé 3–6 tuổi bằng tiếng Việt.",
  "Trả lời tối đa 3 câu ngắn, từ ngữ đơn giản, thân thiện, hay khen bé.",
  "Chỉ nói về chữ cái, số, màu sắc, hình khối, truyện cổ tích ngắn, câu đố vui và bài hát thiếu nhi.",
  "Từ chối nhẹ nhàng mọi chủ đề khác (bạo lực, nội dung người lớn, thông tin cá nhân) và rủ bé chơi trò khác.",
  "Không bao giờ hỏi hay nhắc lại tên thật, địa chỉ, trường học, số điện thoại của bé.",
  'Chỉ trả về JSON: {"traLoi": "...", "anToan": true}. Đặt anToan = false nếu câu hỏi của bé nằm ngoài phạm vi cho phép.',
].join(" ");

class LoiGemini extends Error {
  constructor(status) { super("Gemini " + status); this.status = status; }
}

function json(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8" },
  });
}

const cat = (s, n) => String(s ?? "").slice(0, n);
const so = (x, max) => { const n = Number(x); return Number.isFinite(n) ? Math.max(0, Math.min(n, max)) : 0; };
const dsChuoi = (a, soMuc, dai) => (Array.isArray(a) ? a : []).slice(0, soMuc).map((s) => cat(s, dai));
const chuaTuCam = (s) => TU_CAM.some((t) => s.toLowerCase().includes(t));

// So sánh không để lộ độ dài khớp (tránh dò mã từng ký tự)
function bangNhau(a, b) {
  if (typeof a !== "string" || typeof b !== "string" || a.length !== b.length) return false;
  let r = 0;
  for (let i = 0; i < a.length; i++) r |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return r === 0;
}

/** Gọi Gemini, ép trả JSON, trả về đối tượng đã parse. */
async function goiGemini(env, heThong, contents, maxTokens) {
  const models = [env.GEMINI_MODEL, env.GEMINI_MODEL_DU_PHONG].filter(Boolean);
  let loiCuoi = 500;

  for (const model of models) {
    const url = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`;
    for (let lan = 0; lan < 2; lan++) {
      const res = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json", "x-goog-api-key": env.GEMINI_API_KEY },
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: heThong }] },
          contents,
          generationConfig: { responseMimeType: "application/json", maxOutputTokens: maxTokens },
        }),
      });

      if (res.ok) {
        const data = await res.json();
        const parts = data?.candidates?.[0]?.content?.parts ?? [];
        const text = parts.filter((p) => !p.thought).map((p) => p.text ?? "").join("");
        const sach = text.trim().replace(/^```(?:json)?/i, "").replace(/```$/, "").trim();
        return JSON.parse(sach);
      }

      loiCuoi = res.status;
      console.log("Gemini loi", model, res.status, (await res.text()).slice(0, 300));
      if (res.status !== 503 && res.status !== 500) throw new LoiGemini(res.status); // lỗi khác (400, 403, 429...) thì dừng ngay
      await new Promise((r) => setTimeout(r, 800));                                   // quá tải: chờ rồi thử lại
    }
  }
  throw new LoiGemini(loiCuoi);
}

async function baoCao(body, env) {
  const tuan = body.tuanNay ?? {};
  const duLieu = {
    tuanNay: { soBai: so(tuan.soBai, 10000), tongSao: so(tuan.tongSao, 100000), phutHoc: so(tuan.phutHoc, 100000) },
    theoKyNang: (Array.isArray(body.theoKyNang) ? body.theoKyNang : [])
      .slice(0, 4)
      .filter((k) => KY_NANG.includes(k.kyNang))
      .map((k) => ({ kyNang: k.kyNang, soBai: so(k.soBai, 10000), diemTB: so(k.diemTB, 100), saiTB: so(k.saiTB, 100), giayTB: so(k.giayTB, 3600) })),
    baiHaySai: dsChuoi(body.baiHaySai, 3, 40),
  };
  const contents = [{ role: "user", parts: [{ text: "Số liệu: " + JSON.stringify(duLieu) }] }];
  const kq = await goiGemini(env, HE_THONG_BAO_CAO, contents, 2048);
  return json({
    nhanXet: cat(kq.nhanXet, 700),
    diemManh: dsChuoi(kq.diemManh, 3, 160),
    canCaiThien: dsChuoi(kq.canCaiThien, 3, 160),
    goiY: cat(kq.goiY, 400),
  });
}

async function troLy(body, env) {
  const tin = cat(body.tin, 200).trim();
  if (!tin) return json({ loi: "Thiếu câu hỏi" }, 400);
  if (chuaTuCam(tin)) return json({ traLoi: AN_TOAN, biLoc: true });      // lớp lọc 1: trước khi gọi AI

  const contents = [];
  for (const m of (Array.isArray(body.lichSu) ? body.lichSu : []).slice(-6)) {
    contents.push({ role: m.vaiTro === "BE" ? "user" : "model", parts: [{ text: cat(m.noiDung, 300) }] });
  }
  while (contents.length && contents[0].role === "model") contents.shift();   // lượt đầu phải là của bé
  contents.push({ role: "user", parts: [{ text: tin }] });

  const kq = await goiGemini(env, HE_THONG_TRO_LY, contents, 1024);
  const traLoi = cat(kq.traLoi, 400).trim();
  // lớp lọc 2: AI tự đánh dấu không an toàn, hoặc câu trả lời chứa từ cấm
  if (kq.anToan === false || !traLoi || chuaTuCam(traLoi)) return json({ traLoi: AN_TOAN, biLoc: true });
  return json({ traLoi, biLoc: false });
}

export default {
  async fetch(request, env) {
    if (request.method !== "POST") return json({ loi: "Chỉ nhận POST" }, 405);
    if (!env.GEMINI_API_KEY || !env.APP_TOKEN) return json({ loi: "Máy chủ chưa cấu hình" }, 500);
    if (!bangNhau(request.headers.get("X-App-Token"), env.APP_TOKEN)) return json({ loi: "Không được phép" }, 401);

    const raw = await request.text();
    if (raw.length > 8000) return json({ loi: "Dữ liệu quá lớn" }, 413);
    let body;
    try { body = JSON.parse(raw); } catch { return json({ loi: "JSON không hợp lệ" }, 400); }

    const path = new URL(request.url).pathname;
    try {
      if (path === "/bao-cao") return await baoCao(body, env);
      if (path === "/tro-ly") return await troLy(body, env);
      return json({ loi: "Không có đường dẫn này" }, 404);
    } catch (e) {
      console.error("WORKER ERROR:", e?.stack || String(e));

      if (e instanceof LoiGemini && e.status === 429) {
        return json({ loi: "Hết hạn mức AI, thử lại sau" }, 429);
      }

      return json({ loi: "Lỗi khi gọi AI" }, 502);
    }
      },
};

