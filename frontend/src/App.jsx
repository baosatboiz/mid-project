import { useEffect, useMemo, useState, useRef } from "react";
import Payment from "./Payment";

const CURRENCY = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
  maximumFractionDigits: 0,
});

const FALLBACK_IMAGE =
  "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=1200&q=80";

const HERO_IMAGE =
  "https://images.unsplash.com/photo-1515955656352-a1fa3ffcd111?auto=format&fit=crop&w=1800&q=80";

function App() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [query, setQuery] = useState("");
  const [activeCategoryName, setActiveCategoryName] = useState("TẤT CẢ SẢN PHẨM");
  const [selectedId, setSelectedId] = useState("");
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [isAuthOpen, setIsAuthOpen] = useState(false);
  const [isPaymentOpen, setIsPaymentOpen] = useState(false);
  const [paymentPreselect, setPaymentPreselect] = useState({ orderId: "", amount: "" });
  const [isCartOpen, setIsCartOpen] = useState(false);
  const [cart, setCart] = useState([]);
  const [checkoutLoading, setCheckoutLoading] = useState(false);
  const [checkoutMessage, setCheckoutMessage] = useState("");
  const [authTab, setAuthTab] = useState("login");
  const [authLoading, setAuthLoading] = useState(false);
  const [authMessage, setAuthMessage] = useState("");
  const [myOrders, setMyOrders] = useState(null);
  const [ordersLoading, setOrdersLoading] = useState(false);
  const [accessToken, setAccessToken] = useState(() => localStorage.getItem("accessToken") || "");
  const [signupForm, setSignupForm] = useState({
    username: "",
    password: "",
    email: "",
    firstName: "",
    lastName: "",
  });
  const [loginForm, setLoginForm] = useState({
    username: "",
    password: "",
  });
  
  const catalogRef = useRef(null);

  useEffect(() => {
    void loadProducts("");
  }, []);

  useEffect(() => {
    if (!selectedId) {
      setDetail(null);
      return;
    }
    void loadProductDetail(selectedId);
  }, [selectedId]);

  const heroProduct = useMemo(() => products[0] ?? null, [products]);

  async function loadProducts(searchTerm, categoryId = "") {
    setLoading(true);
    setError("");
    try {
      const params = new URLSearchParams({ page: "1", size: "18" });
      if (searchTerm.trim()) {
        params.set("q", searchTerm.trim());
      }
      if (categoryId) {
        params.set("categoryId", categoryId);
      }

      const response = await fetch(`/api/v1/products?${params.toString()}`);
      if (!response.ok) {
        throw new Error(`Request failed with status ${response.status}`);
      }

      const payload = await response.json();
      setProducts(payload?.result?.data ?? []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load products");
      setProducts([]);
    } finally {
      setLoading(false);
    }
  }

  async function loadProductDetail(productId) {
    setDetailLoading(true);
    try {
      const response = await fetch(`/api/v1/products/${productId}`);
      if (!response.ok) {
        throw new Error("Failed to load product detail");
      }
      const payload = await response.json();
      setDetail(payload?.result ?? null);
    } catch {
      setDetail(null);
    } finally {
      setDetailLoading(false);
    }
  }

  function handleSearchSubmit(event) {
    event.preventDefault();
    setActiveCategoryName(query ? `SEARCH: ${query}`.toUpperCase() : "TẤT CẢ SẢN PHẨM");
    void loadProducts(query);
    catalogRef.current?.scrollIntoView({ behavior: "smooth" });
  }

  const handleNavClick = (e, searchTerm, categoryId = "", categoryName = "TẤT CẢ SẢN PHẨM") => {
    e.preventDefault();
    setQuery(searchTerm);
    setActiveCategoryName(categoryName);
    void loadProducts(searchTerm, categoryId);
    catalogRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  const SHOE_IMAGES = [
    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1608231387042-66d1773070a5?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1491553895911-0055eca6402d?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1560769629-975ec94e6a86?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1511556532299-8f662fc26c06?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1579338559194-a162d19bf842?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1605348532760-6753d2c43329?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1521774971864-62e842046145?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1584735174965-48c48d7028a6?auto=format&fit=crop&w=800&q=80",
    "https://images.unsplash.com/photo-1514989940723-e8e51635b782?auto=format&fit=crop&w=800&q=80"
  ];

  function productImage(productId) {
    if (!productId) return FALLBACK_IMAGE;
    let hash = 0;
    for (let i = 0; i < productId.length; i++) {
       hash = productId.charCodeAt(i) + ((hash << 5) - hash);
    }
    return SHOE_IMAGES[Math.abs(hash) % SHOE_IMAGES.length];
  }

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

  async function handleSignupSubmit(event) {
    event.preventDefault();
    setAuthLoading(true);
    setAuthMessage("");
    try {
      const response = await fetch("/api/v1/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(signupForm),
      });

      const { message } = await parseApiResponse(response);
      if (!response.ok) {
        throw new Error(message);
      }

      setAuthTab("login");
      setLoginForm((prev) => ({ ...prev, username: signupForm.username || prev.username }));
      setAuthMessage("Đăng ký thành công. Bạn có thể đăng nhập ngay.");
    } catch (err) {
      setAuthMessage(err instanceof Error ? err.message : "Đăng ký thất bại");
    } finally {
      setAuthLoading(false);
    }
  }

  async function handleLoginSubmit(event) {
    event.preventDefault();
    setAuthLoading(true);
    setAuthMessage("");
    try {
      const response = await fetch("/api/v1/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(loginForm),
      });

      const { payload, message } = await parseApiResponse(response);
      if (!response.ok) {
        throw new Error(message);
      }

      const token = payload?.result?.accessToken || "";
      if (!token) {
        throw new Error("Login succeeded but no accessToken returned");
      }

      localStorage.setItem("accessToken", token);
      setAccessToken(token);
      setAuthMessage("Chào mừng quay trở lại. Bạn đã đăng nhập.");
      setIsAuthOpen(false);
    } catch (err) {
      setAuthMessage(err instanceof Error ? err.message : "Đăng nhập thất bại");
    } finally {
      setAuthLoading(false);
    }
  }

  async function loadMyOrders() {
    if (!accessToken) return;
    setOrdersLoading(true);
    setAuthMessage("");
    try {
      const myInfoRes = await fetch("/api/v1/users/my-info", {
        headers: { "Authorization": `Bearer ${accessToken}` }
      });
      const myInfoBody = await parseApiResponse(myInfoRes);
      if (!myInfoRes.ok) throw new Error(myInfoBody.message || "Không thể tải thông tin hồ sơ");

      const userId = myInfoBody?.payload?.result?.userId;
      if (!userId) throw new Error("Could not find userId");

      const ordersRes = await fetch(`/api/v1/orders/user/${userId}`, {
        headers: { "Authorization": `Bearer ${accessToken}` }
      });
      const ordersBody = await parseApiResponse(ordersRes);
      if (!ordersRes.ok) throw new Error(ordersBody.message || "Không thể tải danh sách đơn hàng");

      setMyOrders(ordersBody?.payload?.result || []);
    } catch (err) {
      setAuthMessage(err instanceof Error ? err.message : "Error loading orders");
    } finally {
      setOrdersLoading(false);
    }
  }

  function handleLogout() {
    localStorage.removeItem("accessToken");
    setAccessToken("");
    setMyOrders(null);
    setAuthMessage("Bạn đã đăng xuất.");
    setIsAuthOpen(false);
  }

  function handleAddToCart(product) {
    setCart((prev) => {
      const existing = prev.find(item => item.productId === product.productId);
      if (existing) {
        return prev.map(item => item.productId === product.productId ? { ...item, quantity: item.quantity + 1 } : item);
      }
      return [...prev, { ...product, quantity: 1 }];
    });
    alert(`${product.name} đã được thêm vào giỏ hàng`);
  }

  async function handleCheckout() {
    if (!accessToken) {
      setCheckoutMessage("Vui lòng đăng nhập để tiến hành thanh toán.");
      setIsCartOpen(false);
      setIsAuthOpen(true);
      return;
    }
    if (cart.length === 0) {
      setCheckoutMessage("Giỏ hàng của bạn đang trống.");
      return;
    }

    setCheckoutLoading(true);
    setCheckoutMessage("");
    
    try {
      const items = cart.map(item => ({
        productId: item.productId,
        quantity: item.quantity,
        price: item.price
      }));

      const response = await fetch("/api/v1/orders", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${accessToken}`
        },
        body: JSON.stringify({ items })
      });

      const { payload, message } = await parseApiResponse(response);
      if (!response.ok) {
        throw new Error(message || "Thanh toán thất bại");
      }

      const createdOrder = payload?.result;
      setCart([]); 
      setIsCartOpen(false);
      setCheckoutMessage("");
      
      if (createdOrder) {
        setPaymentPreselect({ orderId: createdOrder.orderId, amount: createdOrder.totalAmount });
        alert(`Đã tạo đơn hàng! Đang chuyển sang trang Thanh toán. Mã đơn: ${createdOrder.orderId}`);
        setIsPaymentOpen(true);
      }
      
    } catch (err) {
      setCheckoutMessage(err instanceof Error ? err.message : "Đã xảy ra lỗi trong quá trình đặt hàng");
    } finally {
      setCheckoutLoading(false);
    }
  }

  return (
    <div className="page-container">
      <header className="header-nav">
        <div className="nav-logo-area" onClick={(e) => handleNavClick(e, "", "", "TẤT CẢ SẢN PHẨM")} style={{ cursor: 'pointer' }}>
          <div className="nav-logo-bars">
            <span></span><span></span><span></span>
          </div>
          <p className="nav-logo-text font-display italic-bold">PERFORMANCE</p>
        </div>

        <nav className="nav-links" aria-label="Primary navigation">
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "", "TẤT CẢ SẢN PHẨM")}>TẤT CẢ</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_01", "NAM")}>NAM</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_04", "NỮ")}>NỮ</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_05", "TRẺ EM")}>TRẺ EM</a>
          <a href="#" className="nav-link font-display" style={{color: "red"}} onClick={(e) => handleNavClick(e, "", "cat_shoes_06", "GIẢM GIÁ")}>GIẢM GIÁ</a>
        </nav>

        <div className="nav-actions">
          <form className="search-form" onSubmit={handleSearchSubmit}>
            <input
              type="text"
              value={query}
              placeholder="TÌM SẢN PHẨM"
              onChange={(e) => setQuery(e.target.value)}
              aria-label="Search products"
              className="search-input"
            />
            <button type="submit" className="btn-inline font-display">
              GO
            </button>
          </form>

          <button
            type="button"
            className="btn-outline font-display"
            onClick={() => setIsCartOpen(true)}
          >
            GIỎ HÀNG • {cart.length}
          </button>

          <button
            type="button"
            className="btn-outline font-display"
            onClick={() => { setPaymentPreselect({ orderId: "", amount: "" }); setIsPaymentOpen(true); }}
          >
            PAYMENT
          </button>

          <button
            type="button"
            onClick={() => setIsAuthOpen(true)}
            className="btn-outline font-display"
          >
            {accessToken ? "TÀI KHOẢN • ON" : "TÀI KHOẢN"}
          </button>
        </div>
      </header>

      <section className="hero-section">
        <img src={HERO_IMAGE} alt="Athletic shoe campaign" className="hero-bg" />
        <div className="hero-overlay" />
        <div className="hero-content">
          <p className="hero-subtitle font-display">MÙA MỚI / HIỆU SUẤT TỐI ĐA</p>
          <h1 className="hero-title font-display italic-bold">
            ĐỘT PHÁ TỪNG BƯỚC CHẠY
          </h1>
          <p className="hero-desc">
            Được thiết kế cho tốc độ, sự ổn định và di chuyển suốt cả ngày. Sẵn sàng cho mọi cuộc đua và hơn thế nữa.
          </p>
          <div className="hero-actions">
            <button className="btn-primary font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_01", "NAM")}>MUA ĐỒ NAM</button>
            <button className="btn-secondary font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_04", "NỮ")}>MUA ĐỒ NỮ</button>
          </div>

          <div className="hero-featured">
            <span className="font-display" style={{fontSize: '0.875rem', letterSpacing: '2px'}}>NỔI BẬT</span>
            <span className="font-display italic-bold" style={{fontSize: '1.25rem'}}>
              {heroProduct?.name ?? "ULTRALIGHT RUNNER"}
            </span>
            <span className="font-display" style={{color: 'var(--color-accent)'}}>
              {heroProduct ? CURRENCY.format(heroProduct.price) : "$149"}
            </span>
          </div>
        </div>
      </section>

      <main className="main-content" ref={catalogRef}>
        <div className="section-header">
          <div className="section-title">
            <p className="font-display" style={{color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>DANH MỤC HIỆU SUẤT</p>
            <h2 className="font-display italic-bold">{activeCategoryName}</h2>
          </div>
          <span className="section-meta font-display">{products.length} SẢN PHẨM</span>
        </div>

        {loading && <p className="state-message">ĐANG TẢI DANH MỤC...</p>}
        {error && <p className="state-message error-message">{error.toUpperCase()}</p>}
        {!loading && !error && products.length === 0 && (
          <p className="state-message">KHÔNG TÌM THẤY SẢN PHẨM CHO TỪ KHÓA NÀY.</p>
        )}

        <div className="product-grid">
          {products.map((product) => (
            <article className="product-card" key={product.productId} onClick={() => setSelectedId(product.productId)}>
              <div className="product-img-wrapper">
                <img
                  src={productImage(product.productId)}
                  alt={product.name}
                  className="product-img"
                />
              </div>
              <div className="product-info">
                <h3 className="product-name font-display italic-bold">{product.name}</h3>
                <p className="product-price">{CURRENCY.format(product.price)}</p>
                <p className="product-stock font-display">{product.stock} TRONG KHO</p>
                <div>
                  <span className="product-btn">XEM CHI TIẾT</span>
                </div>
              </div>
            </article>
          ))}
        </div>
      </main>

      {selectedId && (
        <div className="overlay">
          <aside className="side-panel">
            <div className="panel-header">
              <div>
                <p className="font-display" style={{fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>THÔNG TIN SẢN PHẨM</p>
                <h2 className="font-display italic-bold">CHI TIẾT</h2>
              </div>
              <button type="button" onClick={() => setSelectedId("")} className="btn-close">
                CLOSE
              </button>
            </div>

            <div className="panel-body">
              {detailLoading && <p className="state-message">ĐANG TẢI CHI TIẾT...</p>}

              {!detailLoading && detail && (
                <div>
                  <img
                    src={productImage(detail.productId)}
                    alt={detail.name}
                    className="detail-img"
                  />
                  <h3 className="detail-title font-display italic-bold">{detail.name}</h3>
                  <p className="detail-price">{CURRENCY.format(detail.price)}</p>
                  
                  <div className="detail-grid">
                    <p className="detail-label">Danh mục</p>
                    <p className="detail-value font-display">{detail.categoryId || "N/A"}</p>
                    <p className="detail-label">Tồn kho</p>
                    <p className="detail-value font-display">{detail.stock}</p>
                    <p className="detail-label">Kiểu dáng</p>
                    <p className="detail-value font-display">CƠ BẢN</p>
                    <p className="detail-label">Sử dụng</p>
                    <p className="detail-value font-display">CHẠY BỘ / THỜI TRANG</p>
                  </div>
                  
                  <p className="detail-desc">{detail.description || "Không có mô tả cho sản phẩm này."}</p>
                  
                  <button className="btn-block" onClick={() => handleAddToCart(detail)}>THÊM VÀO GIỎ HÀNG</button>
                </div>
              )}
            </div>
          </aside>
        </div>
      )}

      {isAuthOpen && (
        <div className="overlay">
          <aside className="side-panel">
            <div className="panel-header">
              <div>
                <p className="font-display" style={{fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>KHU VỰC THÀNH VIÊN</p>
                <h3 className="font-display italic-bold" style={{fontSize: '2rem'}}>
                  {!accessToken ? (authTab === "login" ? "SIGN IN" : "CREATE ACCOUNT") : "MY ACCOUNT"}
                </h3>
              </div>
              <button type="button" onClick={() => setIsAuthOpen(false)} className="btn-close">
                CLOSE
              </button>
            </div>

            <div className="panel-body">
              {!accessToken && (
                <div className="auth-tabs">
                  <button type="button" className={`tab-btn ${authTab === "login" ? "active" : ""}`} onClick={() => setAuthTab("login")}>ĐĂNG NHẬP</button>
                  <button type="button" className={`tab-btn ${authTab === "signup" ? "active" : ""}`} onClick={() => setAuthTab("signup")}>ĐĂNG KÝ</button>
                </div>
              )}

              {!accessToken && authTab === "login" && (
                <form onSubmit={handleLoginSubmit}>
                  <div className="form-group">
                    <input type="text" placeholder="TÊN ĐĂNG NHẬP" value={loginForm.username} onChange={(e) => setLoginForm((prev) => ({ ...prev, username: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="password" placeholder="MẬT KHẨU" value={loginForm.password} onChange={(e) => setLoginForm((prev) => ({ ...prev, password: e.target.value }))} required className="form-input" />
                  </div>
                  <button type="submit" disabled={authLoading} className="btn-block" style={{marginTop: '1rem', opacity: authLoading ? 0.7 : 1}}>
                    {authLoading ? "PROCESSING..." : "LOGIN"}
                  </button>
                </form>
              )}

              {authTab === "signup" && (
                <form className="form-grid" onSubmit={handleSignupSubmit}>
                  <div className="form-group">
                    <input type="text" placeholder="TÊN ĐĂNG NHẬP" value={signupForm.username} onChange={(e) => setSignupForm((prev) => ({ ...prev, username: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="email" placeholder="EMAIL" value={signupForm.email} onChange={(e) => setSignupForm((prev) => ({ ...prev, email: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group full-width">
                    <input type="password" placeholder="MẬT KHẨU" value={signupForm.password} onChange={(e) => setSignupForm((prev) => ({ ...prev, password: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="text" placeholder="TÊN" value={signupForm.firstName} onChange={(e) => setSignupForm((prev) => ({ ...prev, firstName: e.target.value }))} className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="text" placeholder="HỌ" value={signupForm.lastName} onChange={(e) => setSignupForm((prev) => ({ ...prev, lastName: e.target.value }))} className="form-input" />
                  </div>
                  <div className="full-width">
                    <button type="submit" disabled={authLoading} className="btn-block" style={{marginTop: '1rem', opacity: authLoading ? 0.7 : 1}}>
                      {authLoading ? "PROCESSING..." : "CREATE ACCOUNT"}
                    </button>
                  </div>
                </form>
              )}

              {accessToken && (
                <div>
                  <button 
                    type="button" 
                    className="btn-outline font-display" 
                    style={{width: '100%', marginBottom: '2rem'}} 
                    onClick={loadMyOrders}
                    disabled={ordersLoading}
                  >
                    {ordersLoading ? "LOADING ORDERS..." : "LOAD ORDER HISTORY"}
                  </button>

                  {myOrders && (
                    <div style={{marginBottom: '2rem'}}>
                      <h4 className="font-display italic-bold" style={{marginBottom: '1rem'}}>LỊCH SỬ ĐƠN HÀNG</h4>
                      {myOrders.length === 0 ? (
                        <p>Bạn chưa có đơn hàng nào.</p>
                      ) : (
                        <div style={{display: 'flex', flexDirection: 'column', gap: '1rem'}}>
                          {myOrders.map((order, idx) => (
                            <div key={idx} style={{border: '1px solid var(--color-black)', padding: '1rem', background: '#fcfcfc'}}>
                              <p className="font-display"><strong>Mã ĐH:</strong> {order.orderId}</p>
                              <p><strong>Trạng thái:</strong> {order.status}</p>
                              <p><strong>Tổng tiền:</strong> {CURRENCY.format(order.totalAmount)}</p>
                              <button 
                                className="btn-inline font-display" 
                                style={{marginTop: '0.5rem', height: '30px', padding: '0 0.5rem', fontSize: '0.75rem'}}
                                onClick={() => {
                                  setPaymentPreselect({ orderId: order.orderId, amount: order.totalAmount });
                                  setIsAuthOpen(false);
                                  setIsPaymentOpen(true);
                                }}
                              >
                                OPEN PAYMENT
                              </button>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>
                  )}

                  <button type="button" className="btn-block" style={{marginTop: '2rem', background: 'var(--color-black)', color: 'var(--color-white)', borderColor: 'var(--color-black)'}} onClick={handleLogout}>
                    LOGOUT
                  </button>
                </div>
              )}

              {authMessage && <div className="form-message">{authMessage.toUpperCase()}</div>}
            </div>
          </aside>
        </div>
      )}

      {isCartOpen && (
        <div className="overlay">
          <aside className="side-panel">
            <div className="panel-header">
              <div>
                <p className="font-display" style={{fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>LỰA CHỌN CỦA BẠN</p>
                <h3 className="font-display italic-bold" style={{fontSize: '2rem'}}>
                  SHOPPING CART
                </h3>
              </div>
              <button type="button" onClick={() => setIsCartOpen(false)} className="btn-close">
                CLOSE
              </button>
            </div>

            <div className="panel-body">
              {cart.length === 0 ? (
                <p className="state-message">GIỎ HÀNG CỦA BẠN ĐANG TRỐNG.</p>
              ) : (
                <>
                  <div className="cart-items">
                    {cart.map((item, idx) => (
                      <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid #ccc', padding: '1rem 0' }}>
                        <div>
                          <p className="font-display italic-bold">{item.name}</p>
                          <p style={{ color: 'var(--color-gray-dark)', fontSize: '0.875rem' }}>SL: {item.quantity}</p>
                        </div>
                        <p className="font-display">{CURRENCY.format(item.price * item.quantity)}</p>
                      </div>
                    ))}
                  </div>
                  
                  <div style={{ marginTop: '2rem', display: 'flex', justifyContent: 'space-between', fontSize: '1.25rem' }}>
                    <span className="font-display italic-bold">TỔNG CỘNG</span>
                    <span className="font-display italic-bold">
                      {CURRENCY.format(cart.reduce((acc, item) => acc + item.price * item.quantity, 0))}
                    </span>
                  </div>

                  <button 
                    type="button" 
                    className="btn-block" 
                    style={{marginTop: '2rem', opacity: checkoutLoading ? 0.7 : 1}} 
                    onClick={handleCheckout}
                    disabled={checkoutLoading}
                  >
                    {checkoutLoading ? "PROCESSING..." : "PROCEED TO CHECKOUT"}
                  </button>

                  {checkoutMessage && <div className="form-message">{checkoutMessage.toUpperCase()}</div>}
                </>
              )}
            </div>
          </aside>
        </div>
      )}

      {isPaymentOpen && (
        <Payment 
          onClose={() => setIsPaymentOpen(false)} 
          initialOrderId={paymentPreselect.orderId} 
          initialAmount={paymentPreselect.amount} 
          accessToken={accessToken}
        />
      )}
    </div>
  );
}

export default App;
