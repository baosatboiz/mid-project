import { useState } from "react";

const CURRENCY = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
  maximumFractionDigits: 2,
});

const PAYMENT_METHODS = ["COD", "CREDIT_CARD", "BANK_TRANSFER", "WALLET"];

function Payment({ onClose, initialOrderId = "", initialAmount = "", accessToken = "" }) {
  const [mode, setMode] = useState("initiate");
  const [request, setRequest] = useState({ orderId: initialOrderId, amount: initialAmount, paymentMethod: "COD" });
  const [lookupId, setLookupId] = useState("");
  const [paymentResult, setPaymentResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");

  async function parseApiResponse(response) {
    let payload = null;
    try {
      payload = await response.json();
    } catch {
      payload = null;
    }

    return {
      payload,
      message: payload?.message || `Request failed with status ${response.status}`,
    };
  }

  async function handleInitiate(event) {
    event.preventDefault();
    setLoading(true);
    setMessage("");
    setPaymentResult(null);

    const headers = { "Content-Type": "application/json" };
    if (accessToken) {
      headers["Authorization"] = `Bearer ${accessToken}`;
    }

    try {
      const response = await fetch("/api/v1/payments/initiate", {
        method: "POST",
        headers: headers,
        body: JSON.stringify({
          orderId: request.orderId.trim(),
          amount: parseFloat(request.amount),
          paymentMethod: request.paymentMethod,
        }),
      });

      const { payload, message } = await parseApiResponse(response);
      if (!response.ok) {
        throw new Error(message);
      }

      setPaymentResult(payload?.result || null);
      setMessage("Khởi tạo thanh toán thành công.");
    } catch (err) {
      setMessage(err instanceof Error ? err.message : "Không thể khởi tạo thanh toán.");
    } finally {
      setLoading(false);
    }
  }

  async function handleLookup(event) {
    event.preventDefault();
    if (!lookupId.trim()) {
      setMessage("Vui lòng nhập mã thanh toán để tìm kiếm.");
      return;
    }

    setLoading(true);
    setMessage("");
    setPaymentResult(null);

    const headers = {};
    if (accessToken) {
      headers["Authorization"] = `Bearer ${accessToken}`;
    }

    try {
      const response = await fetch(`/api/v1/payments/${lookupId.trim()}`, { headers });
      const { payload, message } = await parseApiResponse(response);
      if (!response.ok) {
        throw new Error(message);
      }

      setPaymentResult(payload?.result || null);
      setMessage("Đã tải chi tiết thanh toán.");
    } catch (err) {
      setMessage(err instanceof Error ? err.message : "Không thể lấy thông tin thanh toán.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="overlay">
      <aside className="side-panel">
        <div className="panel-header">
          <div>
            <p className="font-display" style={{ fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px' }}>
              PAYMENT CENTER
            </p>
            <h3 className="font-display italic-bold" style={{ fontSize: '2rem' }}>
              {mode === "initiate" ? "START PAYMENT" : "TRACK PAYMENT"}
            </h3>
          </div>
          <button type="button" onClick={onClose} className="btn-close">
            CLOSE
          </button>
        </div>

        <div className="panel-body">
          <div className="auth-tabs">
            <button type="button" className={`tab-btn ${mode === "initiate" ? "active" : ""}`} onClick={() => setMode("initiate")}>KHỞI TẠO</button>
            <button type="button" className={`tab-btn ${mode === "lookup" ? "active" : ""}`} onClick={() => setMode("lookup")}>TRA CỨU</button>
          </div>

          {mode === "initiate" && (
            <form onSubmit={handleInitiate}>
              <div className="form-group">
                <input
                  type="text"
                  placeholder="MÃ ĐƠN HÀNG"
                  value={request.orderId}
                  onChange={(e) => setRequest((prev) => ({ ...prev, orderId: e.target.value }))}
                  required
                  className="form-input"
                />
              </div>
              <div className="form-group">
                <input
                  type="number"
                  placeholder="SỐ TIỀN"
                  value={request.amount}
                  onChange={(e) => setRequest((prev) => ({ ...prev, amount: e.target.value }))}
                  required
                  className="form-input"
                  min="0"
                  step="0.01"
                />
              </div>
              <div className="form-group full-width">
                <select
                  className="form-select"
                  value={request.paymentMethod}
                  onChange={(e) => setRequest((prev) => ({ ...prev, paymentMethod: e.target.value }))}
                >
                  {PAYMENT_METHODS.map((method) => (
                    <option key={method} value={method}>{method}</option>
                  ))}
                </select>
              </div>
              <button type="submit" disabled={loading} className="btn-block" style={{ marginTop: '1rem', opacity: loading ? 0.7 : 1 }}>
                {loading ? "PROCESSING..." : "INITIATE PAYMENT"}
              </button>
            </form>
          )}

          {mode === "lookup" && (
            <form onSubmit={handleLookup}>
              <div className="form-group full-width">
                <input
                  type="text"
                  placeholder="MÃ THANH TOÁN"
                  value={lookupId}
                  onChange={(e) => setLookupId(e.target.value)}
                  required
                  className="form-input"
                />
              </div>
              <button type="submit" disabled={loading} className="btn-block" style={{ marginTop: '1rem', opacity: loading ? 0.7 : 1 }}>
                {loading ? "LOOKING UP..." : "FIND PAYMENT"}
              </button>
            </form>
          )}

          {message && <div className="form-message">{message.toUpperCase()}</div>}

          {paymentResult && (
            <div className="payment-summary">
              <h4 className="font-display">Chi tiết thanh toán</h4>
              <div className="payment-summary-item"><span>Mã thanh toán</span><span>{paymentResult.paymentId}</span></div>
              <div className="payment-summary-item"><span>Mã đơn hàng</span><span>{paymentResult.orderId}</span></div>
              <div className="payment-summary-item"><span>Số tiền</span><span>{CURRENCY.format(paymentResult.amount)}</span></div>
              <div className="payment-summary-item"><span>Phương thức</span><span>{paymentResult.paymentMethod}</span></div>
              <div className="payment-summary-item"><span>Trạng thái</span><span>{paymentResult.status}</span></div>
              <div className="payment-summary-item"><span>Mã giao dịch</span><span>{paymentResult.transactionId || "-"}</span></div>
              <div className="payment-summary-item"><span>Lý do thất bại</span><span>{paymentResult.failureReason || "-"}</span></div>
            </div>
          )}
        </div>
      </aside>
    </div>
  );
}

export default Payment;
