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
  const [activeCategoryName, setActiveCategoryName] = useState("ALL PRODUCTS");
  const [selectedId, setSelectedId] = useState("");
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [isAuthOpen, setIsAuthOpen] = useState(false);
  const [isPaymentOpen, setIsPaymentOpen] = useState(false);
  const [authTab, setAuthTab] = useState("login");
  const [authLoading, setAuthLoading] = useState(false);
  const [authMessage, setAuthMessage] = useState("");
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
    setActiveCategoryName(query ? `SEARCH: ${query}`.toUpperCase() : "ALL PRODUCTS");
    void loadProducts(query);
    catalogRef.current?.scrollIntoView({ behavior: "smooth" });
  }

  const handleNavClick = (e, searchTerm, categoryId = "", categoryName = "ALL PRODUCTS") => {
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
      setAuthMessage("Signup successful. You can log in now.");
    } catch (err) {
      setAuthMessage(err instanceof Error ? err.message : "Signup failed");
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
      setAuthMessage("Welcome back. You are logged in.");
      setIsAuthOpen(false);
    } catch (err) {
      setAuthMessage(err instanceof Error ? err.message : "Login failed");
    } finally {
      setAuthLoading(false);
    }
  }

  function handleLogout() {
    localStorage.removeItem("accessToken");
    setAccessToken("");
    setAuthMessage("You have logged out.");
    setIsAuthOpen(false);
  }

  return (
    <div className="page-container">
      <header className="header-nav">
        <div className="nav-logo-area" onClick={(e) => handleNavClick(e, "", "", "ALL PRODUCTS")} style={{ cursor: 'pointer' }}>
          <div className="nav-logo-bars">
            <span></span><span></span><span></span>
          </div>
          <p className="nav-logo-text font-display italic-bold">PERFORMANCE</p>
        </div>

        <nav className="nav-links" aria-label="Primary navigation">
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "", "ALL PRODUCTS")}>ALL</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_01", "MEN")}>MEN</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_04", "WOMEN")}>WOMEN</a>
          <a href="#" className="nav-link font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_05", "KIDS")}>KIDS</a>
          <a href="#" className="nav-link font-display" style={{color: "red"}} onClick={(e) => handleNavClick(e, "", "cat_shoes_06", "SALE")}>SALE</a>
        </nav>

        <div className="nav-actions">
          <form className="search-form" onSubmit={handleSearchSubmit}>
            <input
              type="text"
              value={query}
              placeholder="SEARCH PRODUCTS"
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
            onClick={() => setIsPaymentOpen(true)}
          >
            PAYMENT
          </button>

          <button
            type="button"
            onClick={() => setIsAuthOpen(true)}
            className="btn-outline font-display"
          >
            {accessToken ? "ACCOUNT • ON" : "ACCOUNT"}
          </button>
        </div>
      </header>

      <section className="hero-section">
        <img src={HERO_IMAGE} alt="Athletic shoe campaign" className="hero-bg" />
        <div className="hero-overlay" />
        <div className="hero-content">
          <p className="hero-subtitle font-display">NEW SEASON / ULTRA PERFORMANCE</p>
          <h1 className="hero-title font-display italic-bold">
            IMPACT EVERY STRIDE
          </h1>
          <p className="hero-desc">
            Engineered for speed, stability, and all-day city movement. Built to perform at race pace and beyond.
          </p>
          <div className="hero-actions">
            <button className="btn-primary font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_01", "MEN")}>SHOP MEN</button>
            <button className="btn-secondary font-display" onClick={(e) => handleNavClick(e, "", "cat_shoes_04", "WOMEN")}>SHOP WOMEN</button>
          </div>

          <div className="hero-featured">
            <span className="font-display" style={{fontSize: '0.875rem', letterSpacing: '2px'}}>FEATURED</span>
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
            <p className="font-display" style={{color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>PERFORMANCE CATALOG</p>
            <h2 className="font-display italic-bold">{activeCategoryName}</h2>
          </div>
          <span className="section-meta font-display">{products.length} PRODUCTS</span>
        </div>

        {loading && <p className="state-message">LOADING CATALOG...</p>}
        {error && <p className="state-message error-message">{error.toUpperCase()}</p>}
        {!loading && !error && products.length === 0 && (
          <p className="state-message">NO PRODUCTS FOUND FOR THIS SEARCH.</p>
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
                <p className="product-stock font-display">{product.stock} IN STOCK</p>
                <div>
                  <span className="product-btn">VIEW DETAILS</span>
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
                <p className="font-display" style={{fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>PRODUCT OVERLAY</p>
                <h2 className="font-display italic-bold">DETAILS</h2>
              </div>
              <button type="button" onClick={() => setSelectedId("")} className="btn-close">
                CLOSE
              </button>
            </div>

            <div className="panel-body">
              {detailLoading && <p className="state-message">LOADING DETAILS...</p>}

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
                    <p className="detail-label">Category</p>
                    <p className="detail-value font-display">{detail.categoryId || "N/A"}</p>
                    <p className="detail-label">Stock</p>
                    <p className="detail-value font-display">{detail.stock}</p>
                    <p className="detail-label">Fit</p>
                    <p className="detail-value font-display">REGULAR</p>
                    <p className="detail-label">Usage</p>
                    <p className="detail-value font-display">RUNNING / LIFESTYLE</p>
                  </div>
                  
                  <p className="detail-desc">{detail.description || "No description available."}</p>
                  
                  <button className="btn-block">ADD TO CART</button>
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
                <p className="font-display" style={{fontSize: '0.875rem', color: 'var(--color-gray-dark)', letterSpacing: '2px'}}>MEMBER ACCESS</p>
                <h3 className="font-display italic-bold" style={{fontSize: '2rem'}}>
                  {authTab === "login" && "SIGN IN"}
                  {authTab === "signup" && "CREATE ACCOUNT"}
                </h3>
              </div>
              <button type="button" onClick={() => setIsAuthOpen(false)} className="btn-close">
                CLOSE
              </button>
            </div>

            <div className="panel-body">
              <div className="auth-tabs">
                <button type="button" className={`tab-btn ${authTab === "login" ? "active" : ""}`} onClick={() => setAuthTab("login")}>LOGIN</button>
                <button type="button" className={`tab-btn ${authTab === "signup" ? "active" : ""}`} onClick={() => setAuthTab("signup")}>SIGNUP</button>
              </div>

              {authTab === "login" && (
                <form onSubmit={handleLoginSubmit}>
                  <div className="form-group">
                    <input type="text" placeholder="USERNAME" value={loginForm.username} onChange={(e) => setLoginForm((prev) => ({ ...prev, username: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="password" placeholder="PASSWORD" value={loginForm.password} onChange={(e) => setLoginForm((prev) => ({ ...prev, password: e.target.value }))} required className="form-input" />
                  </div>
                  <button type="submit" disabled={authLoading} className="btn-block" style={{marginTop: '1rem', opacity: authLoading ? 0.7 : 1}}>
                    {authLoading ? "PROCESSING..." : "LOGIN"}
                  </button>
                </form>
              )}

              {authTab === "signup" && (
                <form className="form-grid" onSubmit={handleSignupSubmit}>
                  <div className="form-group">
                    <input type="text" placeholder="USERNAME" value={signupForm.username} onChange={(e) => setSignupForm((prev) => ({ ...prev, username: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="email" placeholder="EMAIL" value={signupForm.email} onChange={(e) => setSignupForm((prev) => ({ ...prev, email: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group full-width">
                    <input type="password" placeholder="PASSWORD" value={signupForm.password} onChange={(e) => setSignupForm((prev) => ({ ...prev, password: e.target.value }))} required className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="text" placeholder="FIRST NAME" value={signupForm.firstName} onChange={(e) => setSignupForm((prev) => ({ ...prev, firstName: e.target.value }))} className="form-input" />
                  </div>
                  <div className="form-group">
                    <input type="text" placeholder="LAST NAME" value={signupForm.lastName} onChange={(e) => setSignupForm((prev) => ({ ...prev, lastName: e.target.value }))} className="form-input" />
                  </div>
                  <div className="full-width">
                    <button type="submit" disabled={authLoading} className="btn-block" style={{marginTop: '1rem', opacity: authLoading ? 0.7 : 1}}>
                      {authLoading ? "PROCESSING..." : "CREATE ACCOUNT"}
                    </button>
                  </div>
                </form>
              )}

              {accessToken && (
                <button type="button" className="btn-block" style={{marginTop: '2rem', background: 'var(--color-black)', color: 'var(--color-white)', borderColor: 'var(--color-black)'}} onClick={handleLogout}>
                  LOGOUT
                </button>
              )}

              {authMessage && <div className="form-message">{authMessage.toUpperCase()}</div>}
            </div>
          </aside>
        </div>
      )}

      {isPaymentOpen && <Payment onClose={() => setIsPaymentOpen(false)} />}
    </div>
  );
}

export default App;
