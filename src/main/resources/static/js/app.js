const { useState, useEffect, useMemo } = React;

// Exact pre-seeded user IDs matching DataInitializer
const DEMO_USERS = {
    CUSTOMER: {
        id: 8,
        mobileNumber: "+919876543210",
        name: "Rahul Sharma",
        role: "CUSTOMER",
        city: "Mumbai",
        address: "Flat 302, Palm Heights, Powai",
        verificationStatus: "VERIFIED"
    },
    GARAGE: {
        id: 2,
        mobileNumber: "+919820112233",
        name: "Rajesh Mistry",
        shopName: "Shree Ram Auto Garage & Spares",
        role: "GARAGE_OWNER",
        sectionType: "AUTOMOTIVE",
        city: "Mumbai",
        address: "Shop 4, Andheri Kurla Road, Andheri East",
        verificationStatus: "VERIFIED"
    },
    MOBILE_SHOP: {
        id: 5,
        mobileNumber: "+919702233445",
        name: "Vikram Patel",
        shopName: "iFix Mobile Tech & Display Lab",
        role: "MOBILE_REPAIR_OWNER",
        sectionType: "ELECTRONIC",
        city: "Mumbai",
        address: "Shop 18, Tara Temple Lane, Lamington Road",
        verificationStatus: "VERIFIED"
    },
    ADMIN: {
        id: 1,
        mobileNumber: "+919999900000",
        name: "Spare Connect Admin",
        role: "ADMIN",
        city: "Mumbai",
        verificationStatus: "VERIFIED"
    }
};

const CITY_COORDS = {
    "Mumbai": { lat: 19.0760, lng: 72.8777 },
    "Delhi": { lat: 28.6139, lng: 77.2090 },
    "Bangalore": { lat: 12.9716, lng: 77.5946 },
    "Chennai": { lat: 13.0827, lng: 80.2707 },
    "Pune": { lat: 18.5204, lng: 73.8567 }
};

function calcDistKm(lat1, lon1, lat2, lon2) {
    if (!lat1 || !lon1 || !lat2 || !lon2) return null;
    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
              Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
              Math.sin(dLon / 2) * Math.sin(dLon / 2);
    return Math.round(R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)) * 10) / 10;
}

const DEFAULT_PRODUCT_IMG = "https://images.unsplash.com/photo-1486262715619-67b85e0b08d3?auto=format&fit=crop&w=600&q=80";
function getProductImage(p) {
    return (p && p.imageUrl && p.imageUrl.trim()) ? p.imageUrl : DEFAULT_PRODUCT_IMG;
}

function App() {
    // Platform state
    const [section, setSection] = useState("AUTOMOTIVE");
    const [moduleType, setModuleType] = useState("ALL");
    const [viewMode, setViewMode] = useState("MARKETPLACE"); // MARKETPLACE, SELLER_DASHBOARD, CUSTOMER_DASHBOARD, ADMIN_DASHBOARD

    // User & Session
    const [currentUser, setCurrentUser] = useState(DEMO_USERS.CUSTOMER);
    const [selectedCity, setSelectedCity] = useState("All India");

    // Catalog & Filtering
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [searchQuery, setSearchQuery] = useState("");
    const [smartSearchHint, setSmartSearchHint] = useState(null);
    const [modelFilter, setModelFilter] = useState("");
    const [selectedCategory, setSelectedCategory] = useState("all");
    const [selectedBrand, setSelectedBrand] = useState("all");
    const [selectedCondition, setSelectedCondition] = useState("all");
    const [maxPrice, setMaxPrice] = useState(20000);
    const [maxDistance, setMaxDistance] = useState(50);

    // Saved / Wishlist (stored in state + localStorage)
    const [savedIds, setSavedIds] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem("sc_saved_ids") || "[]");
        } catch {
            return [];
        }
    });
    const [allKnownProducts, setAllKnownProducts] = useState([]);

    // Modals
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [productReviews, setProductReviews] = useState([]);
    const [activeModal, setActiveModal] = useState(null); // 'DETAIL', 'INQUIRE', 'ORDER', 'REVIEW', 'REPORT', 'AI', 'LOGIN', 'REGISTER_SHOP', 'ADD_PRODUCT', 'EDIT_PRODUCT', 'NOTIFICATIONS'
    const [inquiryRecipient, setInquiryRecipient] = useState(null);
    const [chatMessages, setChatMessages] = useState([]);
    const [aiTab, setAiTab] = useState("FITMENT"); // FITMENT or IMAGE
    const [aiLoading, setAiLoading] = useState(false);
    const [aiFitmentResult, setAiFitmentResult] = useState(null);
    const [aiImageResult, setAiImageResult] = useState(null);
    const [aiImagePreview, setAiImagePreview] = useState(null);
    const [orderQty, setOrderQty] = useState(1);

    // Dashboard sub-tabs
    const [customerTab, setCustomerTab] = useState("ORDERS"); // ORDERS, MY_LISTINGS, SAVED, MESSAGES, REVIEWS
    const [adminTab, setAdminTab] = useState("OVERVIEW"); // OVERVIEW, USERS, LISTINGS, REPORTS

    // Data state
    const [myListings, setMyListings] = useState([]);
    const [newProdImgPreview, setNewProdImgPreview] = useState("");
    const [inquiries, setInquiries] = useState([]);
    const [orders, setOrders] = useState([]);
    const [myReviews, setMyReviews] = useState([]);
    const [notifications, setNotifications] = useState([]);
    const [unreadNotifs, setUnreadNotifs] = useState(0);
    const [analytics, setAnalytics] = useState(null);
    const [pendingShops, setPendingShops] = useState([]);
    const [adminUsers, setAdminUsers] = useState([]);
    const [adminListings, setAdminListings] = useState([]);
    const [adminReports, setAdminReports] = useState([]);
    const [toasts, setToasts] = useState([]);

    // OTP Login modal local state
    const [otpSent, setOtpSent] = useState(false);
    const [otpMobile, setOtpMobile] = useState("+91");

    const showToast = (msg) => {
        const id = Date.now() + Math.random();
        setToasts(prev => [...prev, { id, msg }]);
        setTimeout(() => {
            setToasts(prev => prev.filter(t => t.id !== id));
        }, 3500);
    };

    const toggleSaveProduct = (product) => {
        setSavedIds(prev => {
            const exists = prev.includes(product.id);
            const updated = exists ? prev.filter(id => id !== product.id) : [...prev, product.id];
            localStorage.setItem("sc_saved_ids", JSON.stringify(updated));
            showToast(exists ? "Removed from Saved Products" : "Saved to your Watchlist!");
            return updated;
        });
    };

    // Fetch Products
    const fetchProducts = async (overrideQuery) => {
        setLoading(true);
        const q = overrideQuery !== undefined ? overrideQuery : searchQuery;
        try {
            let url = `/api/products?section=${section}`;
            if (maxPrice < 20000) url += `&maxPrice=${maxPrice}`;
            if (moduleType !== "ALL") url += `&moduleType=${moduleType}`;
            if (selectedCategory !== "all") url += `&category=${encodeURIComponent(selectedCategory)}`;
            if (selectedBrand !== "all") url += `&brand=${encodeURIComponent(selectedBrand)}`;
            if (selectedCondition !== "all") url += `&condition=${selectedCondition}`;
            if (modelFilter.trim()) url += `&model=${encodeURIComponent(modelFilter.trim())}`;
            if (q.trim()) url += `&search=${encodeURIComponent(q.trim())}`;

            if (selectedCity !== "All India") {
                const coords = CITY_COORDS[selectedCity];
                if (coords && maxDistance < 50) {
                    url += `&userLat=${coords.lat}&userLng=${coords.lng}&maxDistanceKm=${maxDistance}`;
                } else {
                    url += `&city=${encodeURIComponent(selectedCity)}`;
                }
            }

            const res = await fetch(url);
            if (res.ok) {
                const data = await res.json();
                setProducts(data);
            }
        } catch (err) {
            console.error("Error fetching products:", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchProducts();
    }, [section, moduleType, selectedCategory, selectedBrand, selectedCondition, selectedCity, maxPrice, maxDistance]);

    // Load all products once for saved wishlist resolution
    useEffect(() => {
        fetch("/api/products").then(r => r.json()).then(setAllKnownProducts).catch(() => {});
    }, []);

    // Load unread notification count whenever user changes
    const refreshNotifications = async () => {
        if (!currentUser?.id) return;
        try {
            const [listRes, countRes] = await Promise.all([
                fetch(`/api/notifications/user/${currentUser.id}`),
                fetch(`/api/notifications/user/${currentUser.id}/unread-count`)
            ]);
            if (listRes.ok) setNotifications(await listRes.json());
            if (countRes.ok) {
                const c = await countRes.json();
                setUnreadNotifs(c.unreadCount || 0);
            }
        } catch {}
    };

    useEffect(() => {
        refreshNotifications();
    }, [currentUser]);

    const categories = useMemo(() => {
        if (section === "AUTOMOTIVE") {
            return ["All Categories", "Clutch Parts", "Brake Parts", "Engine Parts", "Electrical Components", "Suspension Components", "Bike Spare Parts", "Car Spare Parts"];
        }
        return ["All Categories", "Mobile Displays", "Batteries", "Cameras", "Motherboards", "Charging Ports", "Speakers", "Flex Cables"];
    }, [section]);

    const brands = useMemo(() => {
        if (section === "AUTOMOTIVE") {
            return ["All Brands", "Honda", "Royal Enfield", "Maruti Suzuki", "Yamaha", "Hyundai", "Tata", "Bajaj", "TVS"];
        }
        return ["All Brands", "Apple", "Samsung", "OnePlus", "Xiaomi", "Google", "Nokia", "Realme", "Oppo"];
    }, [section]);

    // Fetch Dashboard data when views switch
    const loadDashboardData = async () => {
        if (viewMode === "ADMIN_DASHBOARD") {
            fetch("/api/admin/analytics").then(r => r.json()).then(setAnalytics).catch(() => {});
            fetch("/api/admin/pending-shops").then(r => r.json()).then(setPendingShops).catch(() => {});
            fetch("/api/admin/users").then(r => r.json()).then(setAdminUsers).catch(() => {});
            fetch("/api/admin/listings").then(r => r.json()).then(setAdminListings).catch(() => {});
            fetch("/api/admin/reports").then(r => r.json()).then(setAdminReports).catch(() => {});
        } else if (viewMode === "SELLER_DASHBOARD" && currentUser) {
            fetch(`/api/products/seller/${currentUser.id}`).then(r => r.json()).then(setProducts).catch(() => {});
            fetch(`/api/inquiries/inbox/${currentUser.id}`).then(r => r.json()).then(setInquiries).catch(() => {});
            fetch(`/api/orders/seller/${currentUser.id}`).then(r => r.json()).then(setOrders).catch(() => {});
        } else if (viewMode === "CUSTOMER_DASHBOARD" && currentUser) {
            fetch(`/api/orders/customer/${currentUser.id}`).then(r => r.json()).then(setOrders).catch(() => {});
            fetch(`/api/products/seller/${currentUser.id}`).then(r => r.json()).then(setMyListings).catch(() => {});
            Promise.all([
                fetch(`/api/inquiries/sent/${currentUser.id}`).then(r => r.json()).catch(() => []),
                fetch(`/api/inquiries/inbox/${currentUser.id}`).then(r => r.json()).catch(() => [])
            ]).then(([sent, inbox]) => {
                const combined = [...sent, ...inbox].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
                setInquiries(combined);
            });
            fetch(`/api/reviews/customer/${currentUser.id}`).then(r => r.json()).then(setMyReviews).catch(() => {});
            fetch("/api/products").then(r => r.json()).then(setAllKnownProducts).catch(() => {});
        }
    };

    useEffect(() => {
        loadDashboardData();
    }, [viewMode, currentUser]);

    // Load reviews and fresh product details (increments views) when opening Product Detail
    const openProductDetail = async (p) => {
        setSelectedProduct(p);
        setActiveModal("DETAIL");
        setProductReviews([]);
        try {
            const [prodRes, revRes] = await Promise.all([
                fetch(`/api/products/${p.id}`),
                fetch(`/api/reviews/product/${p.id}`)
            ]);
            if (prodRes.ok) setSelectedProduct(await prodRes.json());
            if (revRes.ok) setProductReviews(await revRes.json());
        } catch {}
    };

    // Open Inquiry Chat Thread
    const openInquiryModal = async (product, recipient) => {
        const targetRecipient = recipient || product?.seller;
        setSelectedProduct(product);
        setInquiryRecipient(targetRecipient);
        setActiveModal("INQUIRE");
        setChatMessages([]);
        if (currentUser?.id && targetRecipient?.id) {
            try {
                const res = await fetch(`/api/inquiries/conversation?user1=${currentUser.id}&user2=${targetRecipient.id}`);
                if (res.ok) setChatMessages(await res.json());
            } catch {}
        }
    };

    // Search + AI Smart Search Typo Detection
    const handleSearchSubmit = async (e) => {
        e.preventDefault();
        setSmartSearchHint(null);
        fetchProducts();
        if (searchQuery.trim().length > 2) {
            try {
                const res = await fetch(`/api/ai/smart-search?q=${encodeURIComponent(searchQuery.trim())}`);
                if (res.ok) {
                    const data = await res.json();
                    if (data.didYouMean) {
                        setSmartSearchHint(data.correctedQuery);
                    }
                }
            } catch {}
        }
    };

    const userCoords = selectedCity !== "All India" ? CITY_COORDS[selectedCity] : null;

    return (
        <div className="app-container">
            {/* Top Navigation Bar */}
            <header className="navbar">
                <div className="nav-container">
                    <div className="brand-logo" onClick={() => { setViewMode("MARKETPLACE"); setActiveModal(null); fetchProducts(); }}>
                        <div className="logo-badge">SC</div>
                        <div className="logo-text">
                            <h1>Spare Connect</h1>
                            <span>Smart Spares & Discontinued Stock</span>
                        </div>
                    </div>

                    {/* Dual Section Switcher */}
                    <div className="section-pills">
                        <button
                            className={`section-pill-btn ${section === "AUTOMOTIVE" ? "active-auto" : ""}`}
                            onClick={() => { setSection("AUTOMOTIVE"); setSelectedCategory("all"); setSelectedBrand("all"); setViewMode("MARKETPLACE"); }}
                        >
                            <span>🚗</span> Automotive Garage Hub
                        </button>
                        <button
                            className={`section-pill-btn ${section === "ELECTRONIC" ? "active-elec" : ""}`}
                            onClick={() => { setSection("ELECTRONIC"); setSelectedCategory("all"); setSelectedBrand("all"); setViewMode("MARKETPLACE"); }}
                        >
                            <span>📱</span> Mobile Electronics Hub
                        </button>
                    </div>

                    {/* Navigation Actions */}
                    <div className="nav-actions">
                        <select
                            className="city-select"
                            value={selectedCity}
                            onChange={(e) => setSelectedCity(e.target.value)}
                        >
                            <option value="All India">📍 All India</option>
                            <option value="Mumbai">📍 Mumbai</option>
                            <option value="Delhi">📍 Delhi</option>
                            <option value="Bangalore">📍 Bangalore</option>
                            <option value="Chennai">📍 Chennai</option>
                            <option value="Pune">📍 Pune</option>
                        </select>

                        <button className="btn-ai-assist" onClick={() => { setAiTab("FITMENT"); setActiveModal("AI"); }}>
                            <span>✨</span> AI Assistant
                        </button>

                        <button className="notif-btn" onClick={() => { refreshNotifications(); setActiveModal("NOTIFICATIONS"); }} title="Notifications">
                            🔔
                            {unreadNotifs > 0 && <span className="notif-badge">{unreadNotifs}</span>}
                        </button>

                        <button className="btn-sm btn-outline" onClick={() => { setOtpSent(false); setActiveModal("LOGIN"); }}>
                            📲 OTP Login
                        </button>

                        <select
                            className="role-badge-btn"
                            value={currentUser.role}
                            onChange={(e) => {
                                const role = e.target.value;
                                if (role === "CUSTOMER") setCurrentUser(DEMO_USERS.CUSTOMER);
                                if (role === "GARAGE_OWNER") setCurrentUser(DEMO_USERS.GARAGE);
                                if (role === "MOBILE_REPAIR_OWNER") setCurrentUser(DEMO_USERS.MOBILE_SHOP);
                                if (role === "ADMIN") setCurrentUser(DEMO_USERS.ADMIN);
                                setViewMode("MARKETPLACE");
                                showToast(`Switched demo profile to ${role}`);
                            }}
                        >
                            <option value="CUSTOMER">👤 Customer ({DEMO_USERS.CUSTOMER.name.split(" ")[0]})</option>
                            <option value="GARAGE_OWNER">🔧 Garage ({DEMO_USERS.GARAGE.name.split(" ")[0]})</option>
                            <option value="MOBILE_REPAIR_OWNER">🛠️ Mobile Shop ({DEMO_USERS.MOBILE_SHOP.name.split(" ")[0]})</option>
                            <option value="ADMIN">🛡️ Admin</option>
                        </select>

                        <button className="btn-sm btn-outline" onClick={() => { setNewProdImgPreview(""); setActiveModal("ADD_PRODUCT"); }}>
                            + Add Product
                        </button>

                        {currentUser.role === "ADMIN" ? (
                            <button className="btn-sm btn-primary" onClick={() => setViewMode("ADMIN_DASHBOARD")}>
                                Admin Panel
                            </button>
                        ) : currentUser.role === "GARAGE_OWNER" || currentUser.role === "MOBILE_REPAIR_OWNER" ? (
                            <button className="btn-sm btn-primary" onClick={() => setViewMode("SELLER_DASHBOARD")}>
                                Seller Hub
                            </button>
                        ) : (
                            <button className="btn-sm btn-primary" onClick={() => setViewMode("CUSTOMER_DASHBOARD")}>
                                My Dashboard
                            </button>
                        )}
                    </div>
                </div>
            </header>

            {/* MARKETPLACE VIEW */}
            {viewMode === "MARKETPLACE" && (
                <>
                    <section className="hero-gateway">
                        <div className="hero-content">
                            <div className="hero-tagline">
                                {section === "AUTOMOTIVE" ? "🚗 Verified Garages • Real-time Workshop Spares" : "📱 Certified Mobile Repair Centers • Board-Level Spares"}
                            </div>
                            <h2 className="hero-title">
                                Locate Genuine <span className={section === "AUTOMOTIVE" ? "highlight-auto" : "highlight-elec"}>Spare Parts</span> & <span className="highlight-auto">Discontinued Inventory</span>
                            </h2>
                            <p className="hero-desc">
                                {section === "AUTOMOTIVE"
                                    ? "Connect directly with verified automobile garages for tested clutch sets, brake calipers, engine spares, and rare discontinued car & bike components."
                                    : "Connect with verified mobile repair labs for OEM extracted displays, tested batteries, motherboards, and rare discontinued smartphone stock."}
                            </p>

                            {/* Global Search Bar */}
                            <form className="search-container" onSubmit={handleSearchSubmit}>
                                <span style={{ fontSize: "1.2rem", paddingLeft: "0.5rem" }}>🔍</span>
                                <input
                                    type="text"
                                    className="search-input"
                                    placeholder={section === "AUTOMOTIVE" ? "Search Part Name, Model (Honda City, RX100), or OEM Part #..." : "Search Part Name, Phone Model (iPhone 11, Nexus 5), or Part #..."}
                                    value={searchQuery}
                                    onChange={(e) => setSearchQuery(e.target.value)}
                                />
                                <button type="submit" className="search-btn">Search Catalog</button>
                            </form>

                            {smartSearchHint && (
                                <div className="smart-search-banner">
                                    ✨ Smart Search: Did you mean{" "}
                                    <button
                                        className="reset-btn"
                                        style={{ textDecoration: "underline", fontSize: "0.9rem" }}
                                        onClick={() => {
                                            setSearchQuery(smartSearchHint);
                                            setSmartSearchHint(null);
                                            fetchProducts(smartSearchHint);
                                        }}
                                    >
                                        {smartSearchHint}
                                    </button>
                                    ?
                                </div>
                            )}

                            {/* Module Tabs */}
                            <div className="module-tabs-wrapper">
                                <div
                                    className={`module-tab-card ${moduleType === "ALL" ? (section === "AUTOMOTIVE" ? "active-tab-auto" : "active-tab-elec") : ""}`}
                                    onClick={() => setModuleType("ALL")}
                                >
                                    <span>📦 All Inventory</span>
                                </div>
                                <div
                                    className={`module-tab-card ${moduleType === "SPARE_PART" ? (section === "AUTOMOTIVE" ? "active-tab-auto" : "active-tab-elec") : ""}`}
                                    onClick={() => setModuleType("SPARE_PART")}
                                >
                                    <span>⚙️ {section === "AUTOMOTIVE" ? "Automotive Spare Parts" : "Electronic Spare Parts"}</span>
                                </div>
                                <div
                                    className={`module-tab-card ${moduleType === "DISCONTINUED" ? (section === "AUTOMOTIVE" ? "active-tab-auto" : "active-tab-elec") : ""}`}
                                    onClick={() => setModuleType("DISCONTINUED")}
                                >
                                    <span>🏆 {section === "AUTOMOTIVE" ? "Discontinued Auto Products" : "Discontinued Electronic Products"}</span>
                                    <span className="rare-badge">Unsold New / Rare</span>
                                </div>
                            </div>
                        </div>
                    </section>

                    <main className="main-layout">
                        {/* Sidebar Filters */}
                        <aside className="filters-sidebar">
                            <div className="filter-header">
                                <h3>Filter Parts</h3>
                                <button className="reset-btn" onClick={() => {
                                    setSelectedCategory("all");
                                    setSelectedBrand("all");
                                    setSelectedCondition("all");
                                    setModelFilter("");
                                    setSearchQuery("");
                                    setSmartSearchHint(null);
                                    setMaxPrice(20000);
                                    setMaxDistance(50);
                                    fetchProducts("");
                                }}>Reset All</button>
                            </div>

                            {/* Vehicle / Mobile Model Filter */}
                            <div className="filter-group">
                                <label>{section === "AUTOMOTIVE" ? "Vehicle Model" : "Mobile / Device Model"}</label>
                                <div style={{ display: "flex", gap: "0.4rem" }}>
                                    <input
                                        type="text"
                                        className="form-control"
                                        style={{ padding: "0.45rem 0.65rem", fontSize: "0.85rem" }}
                                        placeholder={section === "AUTOMOTIVE" ? "e.g. RX100, Swift..." : "e.g. iPhone 11, Lumia..."}
                                        value={modelFilter}
                                        onChange={(e) => setModelFilter(e.target.value)}
                                        onKeyDown={(e) => e.key === "Enter" && fetchProducts()}
                                    />
                                    <button className="btn-sm btn-primary" onClick={() => fetchProducts()}>Go</button>
                                </div>
                            </div>

                            {/* Category Filter */}
                            <div className="filter-group">
                                <label>Category</label>
                                <div className="filter-chips">
                                    {categories.map(cat => (
                                        <button
                                            key={cat}
                                            className={`chip-btn ${selectedCategory.toLowerCase() === cat.toLowerCase() || (cat === "All Categories" && selectedCategory === "all") ? "active" : ""}`}
                                            onClick={() => setSelectedCategory(cat === "All Categories" ? "all" : cat)}
                                        >
                                            {cat}
                                        </button>
                                    ))}
                                </div>
                            </div>

                            {/* Brand Filter */}
                            <div className="filter-group">
                                <label>Brand</label>
                                <div className="filter-chips">
                                    {brands.map(b => (
                                        <button
                                            key={b}
                                            className={`chip-btn ${selectedBrand.toLowerCase() === b.toLowerCase() || (b === "All Brands" && selectedBrand === "all") ? "active" : ""}`}
                                            onClick={() => setSelectedBrand(b === "All Brands" ? "all" : b)}
                                        >
                                            {b}
                                        </button>
                                    ))}
                                </div>
                            </div>

                            {/* Condition Filter */}
                            <div className="filter-group">
                                <label>Condition</label>
                                <div className="filter-chips">
                                    {[
                                        { id: "all", label: "All" },
                                        { id: "NEW", label: "New / NOS" },
                                        { id: "USED_EXCELLENT", label: "Used - Excellent" },
                                        { id: "USED_GOOD", label: "Used - Good" },
                                        { id: "USED_FAIR", label: "Used - Fair" },
                                        { id: "REFURBISHED", label: "Refurbished" }
                                    ].map(cond => (
                                        <button
                                            key={cond.id}
                                            className={`chip-btn ${selectedCondition === cond.id ? "active" : ""}`}
                                            onClick={() => setSelectedCondition(cond.id)}
                                        >
                                            {cond.label}
                                        </button>
                                    ))}
                                </div>
                            </div>

                            {/* Price Slider */}
                            <div className="filter-group">
                                <label>Max Price: {maxPrice >= 20000 ? "Any (₹20,000+)" : `₹${maxPrice.toLocaleString()}`}</label>
                                <div className="range-slider-wrap">
                                    <input
                                        type="range"
                                        className="slider-input"
                                        min="500"
                                        max="20000"
                                        step="250"
                                        value={maxPrice}
                                        onChange={(e) => setMaxPrice(Number(e.target.value))}
                                    />
                                    <div className="range-values">
                                        <span>₹500</span>
                                        <span>₹20,000+</span>
                                    </div>
                                </div>
                            </div>

                            {/* Distance Radius Filter when city is selected */}
                            {selectedCity !== "All India" && (
                                <div className="filter-group">
                                    <label>Distance Radius ({selectedCity}): {maxDistance === 50 ? "Any" : `${maxDistance} km`}</label>
                                    <div className="range-slider-wrap">
                                        <input
                                            type="range"
                                            className="slider-input"
                                            min="5"
                                            max="50"
                                            step="5"
                                            value={maxDistance}
                                            onChange={(e) => setMaxDistance(Number(e.target.value))}
                                        />
                                        <div className="range-values">
                                            <span>5 km</span>
                                            <span>Any</span>
                                        </div>
                                    </div>
                                </div>
                            )}
                        </aside>

                        {/* Product Grid */}
                        <div className="catalog-content">
                            <div className="catalog-toolbar">
                                <div className="results-count">
                                    Showing <strong>{products.length}</strong> available parts in <strong>{selectedCity}</strong>
                                </div>
                                <div style={{ fontSize: "0.85rem", color: "var(--dark-500)" }}>
                                    🛡️ Verified workshops • Condition tested guarantee
                                </div>
                            </div>

                            {loading ? (
                                <div style={{ textAlign: "center", padding: "4rem" }}>
                                    <div className="spinner" style={{ margin: "0 auto 1rem" }}></div>
                                    <p>Loading matching spare parts...</p>
                                </div>
                            ) : products.length === 0 ? (
                                <div style={{ textAlign: "center", padding: "4rem", background: "white", borderRadius: "12px" }}>
                                    <h3>No products found</h3>
                                    <p style={{ color: "var(--dark-500)", marginTop: "0.5rem" }}>
                                        Try widening your price/distance filters or searching for another vehicle/device model.
                                    </p>
                                    <button
                                        className="btn-sm btn-primary"
                                        style={{ marginTop: "1rem" }}
                                        onClick={() => {
                                            setSelectedCategory("all");
                                            setSelectedBrand("all");
                                            setSelectedCondition("all");
                                            setModelFilter("");
                                            setSearchQuery("");
                                            setMaxPrice(20000);
                                            fetchProducts("");
                                        }}
                                    >
                                        Clear Filters
                                    </button>
                                </div>
                            ) : (
                                <div className="product-grid">
                                    {products.map(p => {
                                        const isSaved = savedIds.includes(p.id);
                                        const dist = userCoords ? calcDistKm(userCoords.lat, userCoords.lng, p.latitude, p.longitude) : null;
                                        return (
                                            <div key={p.id} className="product-card">
                                                <div className="card-image-wrap" onClick={() => openProductDetail(p)}>
                                                    <img
                                                        src={getProductImage(p)}
                                                        onError={(e) => { e.target.onerror = null; e.target.src = DEFAULT_PRODUCT_IMG; }}
                                                        alt={p.title}
                                                        className="card-img"
                                                    />
                                                    <div className="card-badges">
                                                        {p.moduleType === "DISCONTINUED" && (
                                                            <span className="discontinued-tag">🏆 Discontinued Rare</span>
                                                        )}
                                                        <span className={`condition-tag condition-${(p.condition || "").toLowerCase().replace("used_", "").replace("_", "-")}`}>
                                                            {p.condition ? p.condition.replace("_", " ") : "Used"}
                                                        </span>
                                                    </div>
                                                    <button
                                                        className="wishlist-btn"
                                                        onClick={(e) => { e.stopPropagation(); toggleSaveProduct(p); }}
                                                        title={isSaved ? "Remove from Saved" : "Save Product"}
                                                    >
                                                        {isSaved ? "❤️" : "🤍"}
                                                    </button>
                                                </div>

                                                <div className="card-body">
                                                    <div className="product-brand">{p.brand} • {p.category} • Qty: {p.quantity}</div>
                                                    <h3 className="product-title" onClick={() => openProductDetail(p)} style={{ cursor: "pointer" }}>
                                                        {p.title}
                                                    </h3>

                                                    <div className="product-compatibility">
                                                        Fits: <strong>{p.modelCompatibility}</strong>
                                                    </div>

                                                    <div className="card-specs">
                                                        <div className="card-specs-row">
                                                            <span>🔬</span> <span>Status: {p.workingStatus || "Tested Working"}</span>
                                                        </div>
                                                        {p.partNumber && (
                                                            <div className="card-specs-row">
                                                                <span>🏷️</span> <span>OEM #: {p.partNumber}</span>
                                                            </div>
                                                        )}
                                                    </div>

                                                    <div className="seller-box">
                                                        <div className="seller-info">
                                                            <div className="seller-shop">
                                                                {p.shopName || p.sellerName}
                                                                {p.seller?.verificationStatus === "VERIFIED" && (
                                                                    <span className="verified-icon" title="Verified Workshop">✓</span>
                                                                )}
                                                                {p.seller?.rating && (
                                                                    <span style={{ fontSize: "0.75rem", color: "#d97706", marginLeft: "0.25rem" }}>
                                                                        ★ {p.seller.rating}
                                                                    </span>
                                                                )}
                                                            </div>
                                                            <div className="seller-loc">
                                                                📍 {p.city || "Local Workshop"}{dist !== null ? ` • ${dist} km away` : ""}
                                                            </div>
                                                        </div>
                                                    </div>

                                                    <div className="card-footer">
                                                        <div className="product-price">₹{p.price?.toLocaleString()}</div>
                                                        <div className="card-actions">
                                                            <button
                                                                className="btn-sm btn-outline"
                                                                onClick={() => openInquiryModal(p, p.seller)}
                                                            >
                                                                Inquire
                                                            </button>
                                                            <button
                                                                className="btn-sm btn-primary"
                                                                disabled={p.quantity <= 0 || p.status !== "ACTIVE" || p.seller?.id === currentUser?.id}
                                                                onClick={() => { setSelectedProduct(p); setOrderQty(1); setActiveModal("ORDER"); }}
                                                            >
                                                                {p.seller?.id === currentUser?.id ? "Your Item" : p.quantity <= 0 ? "Sold Out" : "Buy Now"}
                                                            </button>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        );
                                    })}
                                </div>
                            )}
                        </div>
                    </main>
                </>
            )}

            {/* SELLER DASHBOARD (Garage / Mobile Repair Shop) */}
            {viewMode === "SELLER_DASHBOARD" && (
                <div className="dashboard-view">
                    <div className="dashboard-header">
                        <div>
                            <h2>Workshop Inventory & Customer Desk</h2>
                            <p style={{ color: "var(--dark-500)" }}>
                                Logged in as: <strong>{currentUser.shopName || currentUser.name}</strong> ({currentUser.role === "GARAGE_OWNER" ? "Automobile Garage" : "Mobile Repair Center"})
                            </p>
                        </div>
                        <div style={{ display: "flex", gap: "0.75rem" }}>
                            <button className="btn-sm btn-outline" onClick={() => setViewMode("MARKETPLACE")}>
                                ← Back to Marketplace
                            </button>
                            <button className="btn-sm btn-outline" onClick={() => setActiveModal("REGISTER_SHOP")}>
                                🏪 Workshop Profile
                            </button>
                            <button className="btn-sm btn-primary" onClick={() => setActiveModal("ADD_PRODUCT")}>
                                + List New Spare Part
                            </button>
                        </div>
                    </div>

                    {/* Verification Status Banner */}
                    <div className={`banner-status ${currentUser.verificationStatus === "VERIFIED" ? "banner-verified" : currentUser.verificationStatus === "REJECTED" ? "banner-rejected" : "banner-pending"}`}>
                        <div>
                            <strong>Verification Status: {currentUser.verificationStatus || "PENDING"}</strong> —{" "}
                            {currentUser.verificationStatus === "VERIFIED"
                                ? "Your workshop carries the Verified Trusted Seller badge across all listings."
                                : "Your shop verification is under Admin review. Ensure your address and details are up to date."}
                        </div>
                    </div>

                    <div className="analytics-grid">
                        <div className="stat-card">
                            <h4>Total Listings</h4>
                            <div className="stat-val">{products.length}</div>
                        </div>
                        <div className="stat-card">
                            <h4>Customer Inquiries</h4>
                            <div className="stat-val">{inquiries.length}</div>
                        </div>
                        <div className="stat-card">
                            <h4>Orders Received</h4>
                            <div className="stat-val">{orders.length}</div>
                        </div>
                        <div className="stat-card">
                            <h4>Total Sales</h4>
                            <div className="stat-val">₹{orders.reduce((s, o) => s + (o.totalAmount || 0), 0).toLocaleString()}</div>
                        </div>
                    </div>

                    {/* Inventory Management */}
                    <div className="table-card" style={{ marginBottom: "2rem" }}>
                        <div style={{ padding: "1rem", borderBottom: "1px solid var(--dark-200)", display: "flex", justifyContent: "space-between" }}>
                            <h3 style={{ fontSize: "1.1rem" }}>Inventory Management</h3>
                        </div>
                        <table className="custom-table">
                            <thead>
                                <tr>
                                    <th>Part Title</th>
                                    <th>Module</th>
                                    <th>Compatible Models</th>
                                    <th>Condition</th>
                                    <th>Price</th>
                                    <th>Qty</th>
                                    <th>Views</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {products.length === 0 ? (
                                    <tr><td colSpan="9" style={{ textAlign: "center", padding: "2rem" }}>No listings yet. Click "+ List New Spare Part" to publish inventory.</td></tr>
                                ) : products.map(p => (
                                    <tr key={p.id}>
                                        <td><strong>{p.title}</strong></td>
                                        <td>{p.moduleType === "DISCONTINUED" ? "🏆 Discontinued" : "⚙️ Spare Part"}</td>
                                        <td>{p.modelCompatibility}</td>
                                        <td>{p.condition}</td>
                                        <td>₹{p.price?.toLocaleString()}</td>
                                        <td>{p.quantity}</td>
                                        <td>{p.viewsCount || 0}</td>
                                        <td><span className={`condition-tag ${p.status === "ACTIVE" ? "condition-new" : "condition-fair"}`}>{p.status}</span></td>
                                        <td>
                                            <div style={{ display: "flex", gap: "0.4rem" }}>
                                                <button
                                                    className="btn-sm btn-outline"
                                                    onClick={() => { setSelectedProduct(p); setActiveModal("EDIT_PRODUCT"); }}
                                                >
                                                    Edit
                                                </button>
                                                <button
                                                    className="btn-sm btn-outline"
                                                    onClick={async () => {
                                                        const nextStatus = p.status === "ACTIVE" ? "SOLD_OUT" : "ACTIVE";
                                                        await fetch(`/api/products/${p.id}/status?status=${nextStatus}`, { method: "PATCH" });
                                                        showToast(`Listing marked as ${nextStatus}`);
                                                        loadDashboardData();
                                                    }}
                                                >
                                                    {p.status === "ACTIVE" ? "Mark Sold" : "Activate"}
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {/* Sales Tracking / Seller Orders */}
                    <div className="table-card" style={{ marginBottom: "2rem" }}>
                        <div style={{ padding: "1rem", borderBottom: "1px solid var(--dark-200)" }}>
                            <h3 style={{ fontSize: "1.1rem" }}>Sales Tracking & Customer Orders</h3>
                        </div>
                        <table className="custom-table">
                            <thead>
                                <tr>
                                    <th>Order #</th>
                                    <th>Part</th>
                                    <th>Customer</th>
                                    <th>Method</th>
                                    <th>Total</th>
                                    <th>Status</th>
                                    <th>Update Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                {orders.length === 0 ? (
                                    <tr><td colSpan="7" style={{ textAlign: "center", padding: "2rem" }}>No orders yet</td></tr>
                                ) : orders.map(o => (
                                    <tr key={o.id}>
                                        <td><strong>{o.orderNumber}</strong></td>
                                        <td>{o.product?.title}</td>
                                        <td>{o.customer?.name} ({o.customer?.mobileNumber})</td>
                                        <td>{o.deliveryMethod}</td>
                                        <td>₹{o.totalAmount?.toLocaleString()}</td>
                                        <td><span className="condition-tag condition-excellent">{o.status}</span></td>
                                        <td>
                                            {o.status !== "COMPLETED" && o.status !== "CANCELLED" && (
                                                <div style={{ display: "flex", gap: "0.4rem" }}>
                                                    {o.status === "CONFIRMED" && (
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            onClick={async () => {
                                                                await fetch(`/api/orders/${o.id}/status?status=READY_FOR_PICKUP`, { method: "PATCH" });
                                                                showToast("Customer notified: Ready for pickup/dispatch!");
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            Ready
                                                        </button>
                                                    )}
                                                    <button
                                                        className="btn-sm btn-primary"
                                                        onClick={async () => {
                                                            await fetch(`/api/orders/${o.id}/status?status=COMPLETED`, { method: "PATCH" });
                                                            showToast("Order marked Completed!");
                                                            loadDashboardData();
                                                        }}
                                                    >
                                                        Complete
                                                    </button>
                                                </div>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {/* Incoming Customer Inquiries */}
                    <div className="table-card">
                        <div style={{ padding: "1rem", borderBottom: "1px solid var(--dark-200)" }}>
                            <h3 style={{ fontSize: "1.1rem" }}>Incoming Customer Inquiries</h3>
                        </div>
                        <table className="custom-table">
                            <thead>
                                <tr>
                                    <th>Part</th>
                                    <th>Customer</th>
                                    <th>Inquiry Type</th>
                                    <th>Message</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                {inquiries.length === 0 ? (
                                    <tr><td colSpan="5" style={{ textAlign: "center", padding: "2rem" }}>No active inquiries yet</td></tr>
                                ) : (
                                    inquiries.map(inq => (
                                        <tr key={inq.id}>
                                            <td>{inq.product?.title}</td>
                                            <td>{inq.sender?.name}</td>
                                            <td><strong>{inq.inquiryType}</strong></td>
                                            <td>"{inq.message}"</td>
                                            <td>
                                                <button
                                                    className="btn-sm btn-outline"
                                                    onClick={async () => {
                                                        if (!inq.read) {
                                                            await fetch(`/api/inquiries/${inq.id}/read`, { method: "PATCH" }).catch(() => {});
                                                        }
                                                        openInquiryModal(inq.product, inq.sender);
                                                    }}
                                                >
                                                    💬 Reply {!inq.read ? "• New" : ""}
                                                </button>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            )}

            {/* CUSTOMER DASHBOARD */}
            {viewMode === "CUSTOMER_DASHBOARD" && (
                <div className="dashboard-view">
                    <div className="dashboard-header">
                        <div>
                            <h2>Customer Dashboard</h2>
                            <p style={{ color: "var(--dark-500)" }}>
                                Logged in as: <strong>{currentUser.name}</strong> ({currentUser.mobileNumber})
                            </p>
                        </div>
                        <div style={{ display: "flex", gap: "0.75rem" }}>
                            <button className="btn-sm btn-outline" onClick={() => setViewMode("MARKETPLACE")}>
                                ← Back to Marketplace
                            </button>
                            <button className="btn-sm btn-primary" onClick={() => { setNewProdImgPreview(""); setActiveModal("ADD_PRODUCT"); }}>
                                + Add Product / Item
                            </button>
                        </div>
                    </div>

                    <div className="dashboard-tabs">
                        <button className={`dash-tab-btn ${customerTab === "ORDERS" ? "active" : ""}`} onClick={() => setCustomerTab("ORDERS")}>
                            🛒 Purchase History ({orders.length})
                        </button>
                        <button className={`dash-tab-btn ${customerTab === "MY_LISTINGS" ? "active" : ""}`} onClick={() => setCustomerTab("MY_LISTINGS")}>
                            📦 My Listings ({myListings.length})
                        </button>
                        <button className={`dash-tab-btn ${customerTab === "SAVED" ? "active" : ""}`} onClick={() => setCustomerTab("SAVED")}>
                            ❤️ Saved Products ({savedIds.length})
                        </button>
                        <button className={`dash-tab-btn ${customerTab === "MESSAGES" ? "active" : ""}`} onClick={() => setCustomerTab("MESSAGES")}>
                            💬 Messages ({inquiries.length})
                        </button>
                        <button className={`dash-tab-btn ${customerTab === "REVIEWS" ? "active" : ""}`} onClick={() => setCustomerTab("REVIEWS")}>
                            ★ My Reviews ({myReviews.length})
                        </button>
                    </div>

                    {customerTab === "ORDERS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Order #</th>
                                        <th>Product</th>
                                        <th>Seller Workshop</th>
                                        <th>Delivery Method</th>
                                        <th>Amount</th>
                                        <th>Status</th>
                                        <th>Review</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {orders.length === 0 ? (
                                        <tr><td colSpan="7" style={{ textAlign: "center", padding: "2rem" }}>No orders placed yet</td></tr>
                                    ) : (
                                        orders.map(o => (
                                            <tr key={o.id}>
                                                <td><strong>{o.orderNumber}</strong></td>
                                                <td>{o.product?.title}</td>
                                                <td>{o.seller?.shopName || o.seller?.name}</td>
                                                <td>{o.deliveryMethod}</td>
                                                <td>₹{o.totalAmount?.toLocaleString()}</td>
                                                <td><span className="condition-tag condition-excellent">{o.status}</span></td>
                                                <td>
                                                    <div style={{ display: "flex", gap: "0.4rem", flexWrap: "wrap" }}>
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            onClick={() => {
                                                                setSelectedProduct(o.product);
                                                                setActiveModal("REVIEW");
                                                            }}
                                                        >
                                                            ★ Rate & Review
                                                        </button>
                                                        {o.status !== "COMPLETED" && o.status !== "CANCELLED" && (
                                                            <button
                                                                className="btn-sm btn-outline"
                                                                style={{ color: "var(--danger)", borderColor: "var(--danger)" }}
                                                                onClick={async () => {
                                                                    const res = await fetch(`/api/orders/${o.id}/status?status=CANCELLED`, { method: "PATCH" });
                                                                    if (res.ok) {
                                                                        showToast("Order cancelled & inventory restored");
                                                                        loadDashboardData();
                                                                        refreshNotifications();
                                                                    } else {
                                                                        const err = await res.json().catch(() => ({}));
                                                                        showToast(err.error || "Could not cancel order");
                                                                    }
                                                                }}
                                                            >
                                                                Cancel
                                                            </button>
                                                        )}
                                                    </div>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {customerTab === "MY_LISTINGS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Part / Item Title</th>
                                        <th>Section</th>
                                        <th>Compatible Models</th>
                                        <th>Price</th>
                                        <th>Qty</th>
                                        <th>Views</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {myListings.length === 0 ? (
                                        <tr><td colSpan="8" style={{ textAlign: "center", padding: "2rem" }}>You haven't listed any items yet. Click "+ Add Product / Item" above to publish!</td></tr>
                                    ) : myListings.map(p => (
                                        <tr key={p.id}>
                                            <td><strong>{p.title}</strong></td>
                                            <td>{p.section}</td>
                                            <td>{p.modelCompatibility}</td>
                                            <td>₹{p.price?.toLocaleString()}</td>
                                            <td>{p.quantity}</td>
                                            <td>{p.viewsCount || 0}</td>
                                            <td><span className={`condition-tag ${p.status === "ACTIVE" ? "condition-new" : "condition-fair"}`}>{p.status}</span></td>
                                            <td>
                                                <div style={{ display: "flex", gap: "0.4rem" }}>
                                                    <button
                                                        className="btn-sm btn-outline"
                                                        onClick={() => { setSelectedProduct(p); setActiveModal("EDIT_PRODUCT"); }}
                                                    >
                                                        Edit
                                                    </button>
                                                    <button
                                                        className="btn-sm btn-outline"
                                                        onClick={async () => {
                                                            const nextStatus = p.status === "ACTIVE" ? "SOLD_OUT" : "ACTIVE";
                                                            await fetch(`/api/products/${p.id}/status?status=${nextStatus}`, { method: "PATCH" });
                                                            showToast(`Listing marked as ${nextStatus}`);
                                                            loadDashboardData();
                                                            fetchProducts();
                                                        }}
                                                    >
                                                        {p.status === "ACTIVE" ? "Mark Sold" : "Activate"}
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {customerTab === "SAVED" && (
                        <div className="product-grid">
                            {allKnownProducts.filter(p => savedIds.includes(p.id)).length === 0 ? (
                                <div style={{ background: "white", padding: "2rem", borderRadius: "12px", gridColumn: "1/-1", textAlign: "center" }}>
                                    No saved products yet. Click the heart icon on any spare part to bookmark it!
                                </div>
                            ) : allKnownProducts.filter(p => savedIds.includes(p.id)).map(p => (
                                <div key={p.id} className="product-card">
                                    <div className="card-image-wrap" onClick={() => openProductDetail(p)} style={{ cursor: "pointer" }}>
                                        <img
                                            src={getProductImage(p)}
                                            onError={(e) => { e.target.onerror = null; e.target.src = DEFAULT_PRODUCT_IMG; }}
                                            alt={p.title}
                                            className="card-img"
                                        />
                                    </div>
                                    <div className="card-body">
                                        <div className="product-brand">{p.brand} • {p.category}</div>
                                        <h3 className="product-title">{p.title}</h3>
                                        <div className="product-price" style={{ margin: "0.5rem 0" }}>₹{p.price?.toLocaleString()}</div>
                                        <div className="card-actions">
                                            <button className="btn-sm btn-primary" onClick={() => openProductDetail(p)}>View Part</button>
                                            <button className="btn-sm btn-outline" onClick={() => toggleSaveProduct(p)}>Remove</button>
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}

                    {customerTab === "MESSAGES" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Part</th>
                                        <th>From / To</th>
                                        <th>Type</th>
                                        <th>Message</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {inquiries.length === 0 ? (
                                        <tr><td colSpan="5" style={{ textAlign: "center", padding: "2rem" }}>No messages yet</td></tr>
                                    ) : inquiries.map(m => {
                                        const otherUser = m.sender?.id === currentUser.id ? m.recipient : m.sender;
                                        return (
                                            <tr key={m.id}>
                                                <td>{m.product?.title}</td>
                                                <td>{m.sender?.id === currentUser.id ? `To: ${m.recipient?.shopName || m.recipient?.name}` : `From: ${m.sender?.shopName || m.sender?.name}`}</td>
                                                <td><strong>{m.inquiryType}</strong></td>
                                                <td>"{m.message}"</td>
                                                <td>
                                                    <button className="btn-sm btn-outline" onClick={() => openInquiryModal(m.product, otherUser)}>
                                                        Open Chat
                                                    </button>
                                                </td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {customerTab === "REVIEWS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th>Rating</th>
                                        <th>Product Review</th>
                                        <th>Seller Review</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {myReviews.length === 0 ? (
                                        <tr><td colSpan="4" style={{ textAlign: "center", padding: "2rem" }}>You haven't submitted any reviews yet</td></tr>
                                    ) : myReviews.map(r => (
                                        <tr key={r.id}>
                                            <td><strong>{r.product?.title}</strong></td>
                                            <td>{"★".repeat(r.rating)} ({r.rating}/5)</td>
                                            <td>{r.productReview}</td>
                                            <td>{r.sellerReview}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            )}

            {/* ADMIN MODERATION PORTAL */}
            {viewMode === "ADMIN_DASHBOARD" && (
                <div className="dashboard-view">
                    <div className="dashboard-header">
                        <div>
                            <h2>Platform Moderation & Verification Hub</h2>
                            <p style={{ color: "var(--dark-500)" }}>
                                Spare Connect Administration • Anti-Fraud & Quality Assurance
                            </p>
                        </div>
                        <div style={{ display: "flex", gap: "0.75rem" }}>
                            <button className="btn-sm btn-outline" onClick={() => setViewMode("MARKETPLACE")}>
                                ← Back to Marketplace
                            </button>
                            <button className="btn-sm btn-primary" onClick={() => { setNewProdImgPreview(""); setActiveModal("ADD_PRODUCT"); }}>
                                + Add Product / Item
                            </button>
                        </div>
                    </div>

                    {analytics && (
                        <div className="analytics-grid">
                            <div className="stat-card">
                                <h4>Auto Garages</h4>
                                <div className="stat-val">{analytics.garageOwners}</div>
                            </div>
                            <div className="stat-card">
                                <h4>Mobile Repair Labs</h4>
                                <div className="stat-val">{analytics.mobileRepairOwners}</div>
                            </div>
                            <div className="stat-card">
                                <h4>Active Listings</h4>
                                <div className="stat-val">{analytics.activeListings}</div>
                            </div>
                            <div className="stat-card">
                                <h4>Total Orders</h4>
                                <div className="stat-val">{analytics.totalOrders}</div>
                            </div>
                            <div className="stat-card">
                                <h4>Open Fraud Reports</h4>
                                <div className="stat-val" style={{ color: "var(--danger)" }}>{analytics.openReports}</div>
                            </div>
                        </div>
                    )}

                    <div className="dashboard-tabs">
                        <button className={`dash-tab-btn ${adminTab === "OVERVIEW" ? "active" : ""}`} onClick={() => setAdminTab("OVERVIEW")}>
                            🏪 Pending Shop Verifications ({pendingShops.length})
                        </button>
                        <button className={`dash-tab-btn ${adminTab === "USERS" ? "active" : ""}`} onClick={() => setAdminTab("USERS")}>
                            👥 User Management ({adminUsers.length})
                        </button>
                        <button className={`dash-tab-btn ${adminTab === "LISTINGS" ? "active" : ""}`} onClick={() => setAdminTab("LISTINGS")}>
                            📦 Listing Moderation ({adminListings.length})
                        </button>
                        <button className={`dash-tab-btn ${adminTab === "REPORTS" ? "active" : ""}`} onClick={() => setAdminTab("REPORTS")}>
                            🚩 Reports & Complaints ({adminReports.length})
                        </button>
                    </div>

                    {adminTab === "OVERVIEW" && (
                        <div className="table-card">
                            <div style={{ padding: "1rem", borderBottom: "1px solid var(--dark-200)" }}>
                                <h3 style={{ fontSize: "1.1rem" }}>Garages & Repair Shops Awaiting Verification</h3>
                            </div>
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Workshop Name</th>
                                        <th>Owner</th>
                                        <th>Section</th>
                                        <th>Address / City</th>
                                        <th>Contact</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {pendingShops.length === 0 ? (
                                        <tr><td colSpan="6" style={{ textAlign: "center", padding: "1.5rem" }}>All registered shops are verified!</td></tr>
                                    ) : (
                                        pendingShops.map(shop => (
                                            <tr key={shop.id}>
                                                <td><strong>{shop.shopName}</strong></td>
                                                <td>{shop.name}</td>
                                                <td>{shop.sectionType}</td>
                                                <td>{shop.city} ({shop.address})</td>
                                                <td>{shop.mobileNumber}</td>
                                                <td>
                                                    <div style={{ display: "flex", gap: "0.5rem" }}>
                                                        <button
                                                            className="btn-sm btn-primary"
                                                            onClick={async () => {
                                                                await fetch(`/api/admin/verify-shop/${shop.id}`, {
                                                                    method: "PATCH",
                                                                    headers: { "Content-Type": "application/json" },
                                                                    body: JSON.stringify({ status: "VERIFIED", adminNotes: "Physical workshop verified" })
                                                                });
                                                                showToast(`Workshop '${shop.shopName}' verified!`);
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            ✓ Verify
                                                        </button>
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            onClick={async () => {
                                                                await fetch(`/api/admin/verify-shop/${shop.id}`, {
                                                                    method: "PATCH",
                                                                    headers: { "Content-Type": "application/json" },
                                                                    body: JSON.stringify({ status: "REJECTED", adminNotes: "Insufficient business proof" })
                                                                });
                                                                showToast(`Workshop '${shop.shopName}' rejected`);
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            ✕ Reject
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {adminTab === "USERS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Name / Shop</th>
                                        <th>Role</th>
                                        <th>Mobile</th>
                                        <th>Verification</th>
                                        <th>Account Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {adminUsers.map(u => (
                                        <tr key={u.id}>
                                            <td><strong>{u.shopName || u.name}</strong><br/><small>{u.city}</small></td>
                                            <td>{u.role}</td>
                                            <td>{u.mobileNumber}</td>
                                            <td>{u.verificationStatus}</td>
                                            <td><span className={`condition-tag ${u.accountStatus === "ACTIVE" ? "condition-new" : "condition-fair"}`}>{u.accountStatus}</span></td>
                                            <td>
                                                {u.role !== "ADMIN" && (
                                                    <div style={{ display: "flex", gap: "0.4rem" }}>
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            onClick={async () => {
                                                                await fetch(`/api/admin/user/${u.id}/account-status?status=WARNED&reason=Quality warning`, { method: "PATCH" });
                                                                showToast(`Warning issued to ${u.name}`);
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            Warn
                                                        </button>
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            style={{ color: u.accountStatus === "SUSPENDED" ? "var(--success)" : "var(--danger)" }}
                                                            onClick={async () => {
                                                                const next = u.accountStatus === "SUSPENDED" ? "ACTIVE" : "SUSPENDED";
                                                                await fetch(`/api/admin/user/${u.id}/account-status?status=${next}&reason=Admin policy review`, { method: "PATCH" });
                                                                showToast(`User ${u.name} status set to ${next}`);
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            {u.accountStatus === "SUSPENDED" ? "Restore" : "Suspend"}
                                                        </button>
                                                    </div>
                                                )}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {adminTab === "LISTINGS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Part Title</th>
                                        <th>Shop</th>
                                        <th>Price</th>
                                        <th>Status</th>
                                        <th>Moderation</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {adminListings.map(p => (
                                        <tr key={p.id}>
                                            <td><strong>{p.title}</strong></td>
                                            <td>{p.shopName || p.sellerName}</td>
                                            <td>₹{p.price?.toLocaleString()}</td>
                                            <td><span className={`condition-tag ${p.status === "ACTIVE" ? "condition-new" : "condition-fair"}`}>{p.status}</span></td>
                                            <td>
                                                <div style={{ display: "flex", gap: "0.4rem" }}>
                                                    <button
                                                        className="btn-sm btn-outline"
                                                        onClick={() => { setSelectedProduct(p); setActiveModal("EDIT_PRODUCT"); }}
                                                    >
                                                        Edit
                                                    </button>
                                                    {p.status !== "REMOVED_BY_ADMIN" ? (
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            style={{ color: "var(--danger)" }}
                                                            onClick={async () => {
                                                                await fetch(`/api/admin/product/${p.id}/moderate?status=REMOVED_BY_ADMIN&reason=Policy violation`, { method: "PATCH" });
                                                                showToast("Listing removed by Admin");
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            Remove Fake/Invalid
                                                        </button>
                                                    ) : (
                                                        <button
                                                            className="btn-sm btn-outline"
                                                            onClick={async () => {
                                                                await fetch(`/api/admin/product/${p.id}/moderate?status=ACTIVE&reason=Restored after review`, { method: "PATCH" });
                                                                showToast("Listing restored");
                                                                loadDashboardData();
                                                            }}
                                                        >
                                                            Restore
                                                        </button>
                                                    )}
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {adminTab === "REPORTS" && (
                        <div className="table-card">
                            <table className="custom-table">
                                <thead>
                                    <tr>
                                        <th>Reported Part</th>
                                        <th>Reported Seller</th>
                                        <th>Reason</th>
                                        <th>Details</th>
                                        <th>Status</th>
                                        <th>Moderation</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {adminReports.length === 0 ? (
                                        <tr><td colSpan="6" style={{ textAlign: "center", padding: "1.5rem" }}>No fraud reports found</td></tr>
                                    ) : (
                                        adminReports.map(rep => (
                                            <tr key={rep.id}>
                                                <td>{rep.product?.title || "Seller Report"}</td>
                                                <td>{rep.reportedSeller?.shopName || rep.reportedSeller?.name}</td>
                                                <td><span className="condition-tag condition-fair">{rep.reason}</span></td>
                                                <td>"{rep.details}"</td>
                                                <td>{rep.status}</td>
                                                <td>
                                                    {rep.status === "OPEN" && (
                                                        <div style={{ display: "flex", gap: "0.4rem" }}>
                                                            <button
                                                                className="btn-sm btn-primary"
                                                                onClick={async () => {
                                                                    await fetch(`/api/admin/report/${rep.id}/resolve?status=RESOLVED_REMOVED&adminNotes=Confirmed violation; warning issued`, { method: "PATCH" });
                                                                    showToast("Report resolved & listing moderated");
                                                                    loadDashboardData();
                                                                }}
                                                            >
                                                                Resolve & Flag
                                                            </button>
                                                            <button
                                                                className="btn-sm btn-outline"
                                                                onClick={async () => {
                                                                    await fetch(`/api/admin/report/${rep.id}/resolve?status=DISMISSED&adminNotes=Verified genuine`, { method: "PATCH" });
                                                                    showToast("Report dismissed");
                                                                    loadDashboardData();
                                                                }}
                                                            >
                                                                Dismiss
                                                            </button>
                                                        </div>
                                                    )}
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            )}

            {/* MODAL 1: PRODUCT DETAIL & CONDITION INSPECTION + REVIEWS + GOOGLE MAPS */}
            {activeModal === "DETAIL" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>

                        <div className="detail-grid">
                            <div className="detail-gallery">
                                <img
                                    src={getProductImage(selectedProduct)}
                                    onError={(e) => { e.target.onerror = null; e.target.src = DEFAULT_PRODUCT_IMG; }}
                                    alt={selectedProduct.title}
                                />
                                <div style={{ marginTop: "1rem", display: "flex", gap: "0.5rem", flexWrap: "wrap" }}>
                                    <span className="condition-tag condition-new">{selectedProduct.condition}</span>
                                    {selectedProduct.moduleType === "DISCONTINUED" && (
                                        <span className="discontinued-tag">🏆 Rare Discontinued Component</span>
                                    )}
                                    <span className="chip-btn">Stock: {selectedProduct.quantity} left</span>
                                    <span className="chip-btn">👁️ {selectedProduct.viewsCount || 0} views</span>
                                </div>
                            </div>

                            <div>
                                <div style={{ fontSize: "0.85rem", color: "var(--dark-500)", textTransform: "uppercase" }}>
                                    {selectedProduct.brand} • {selectedProduct.category}
                                </div>
                                <h2 style={{ fontSize: "1.5rem", fontWeight: 800, margin: "0.5rem 0" }}>
                                    {selectedProduct.title}
                                </h2>
                                <div style={{ fontSize: "1.75rem", fontWeight: 800, color: "var(--dark-900)" }}>
                                    ₹{selectedProduct.price?.toLocaleString()}
                                </div>

                                <div className="product-compatibility" style={{ marginTop: "0.75rem" }}>
                                    Compatible With: <strong>{selectedProduct.modelCompatibility}</strong>
                                </div>

                                {selectedProduct.partNumber && (
                                    <div style={{ fontSize: "0.85rem", margin: "0.5rem 0", color: "var(--dark-600)" }}>
                                        OEM Part Number: <code>{selectedProduct.partNumber}</code>
                                    </div>
                                )}

                                <p style={{ fontSize: "0.95rem", color: "var(--dark-700)", margin: "1rem 0" }}>
                                    {selectedProduct.description}
                                </p>

                                <div className="condition-diagnostic-card">
                                    <h4 style={{ fontSize: "0.85rem", textTransform: "uppercase", marginBottom: "0.75rem", color: "var(--dark-700)" }}>
                                        🔍 Mandated Condition Diagnostic Report
                                    </h4>
                                    <div className="diagnostic-row">
                                        <div className="diagnostic-label">Working Status:</div>
                                        <div className="diagnostic-val">{selectedProduct.workingStatus || "100% Tested Working"}</div>
                                    </div>
                                    <div className="diagnostic-row">
                                        <div className="diagnostic-label">Damage Details:</div>
                                        <div className="diagnostic-val">{selectedProduct.damageDetails || "None / Normal wear"}</div>
                                    </div>
                                    <div className="diagnostic-row">
                                        <div className="diagnostic-label">Repair History:</div>
                                        <div className="diagnostic-val">{selectedProduct.repairHistory || "Original factory sealed"}</div>
                                    </div>
                                </div>

                                <div style={{ background: "white", border: "1px solid var(--dark-200)", padding: "1rem", borderRadius: "10px", margin: "1rem 0" }}>
                                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                                        <div style={{ fontWeight: 700, fontSize: "0.95rem" }}>
                                            Sold by: {selectedProduct.shopName || selectedProduct.sellerName}
                                            {selectedProduct.seller?.verificationStatus === "VERIFIED" && (
                                                <span className="verified-icon" style={{ marginLeft: "0.4rem" }}>✓ Verified Workshop</span>
                                            )}
                                        </div>
                                        {selectedProduct.latitude && selectedProduct.longitude && (
                                            <a
                                                href={`https://www.google.com/maps/search/?api=1&query=${selectedProduct.latitude},${selectedProduct.longitude}`}
                                                target="_blank"
                                                rel="noopener noreferrer"
                                                className="btn-sm btn-outline"
                                                style={{ textDecoration: "none", fontSize: "0.78rem" }}
                                            >
                                                🗺️ Google Maps
                                            </a>
                                        )}
                                    </div>
                                    <div style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginTop: "0.25rem" }}>
                                        📍 {selectedProduct.location} ({selectedProduct.city})
                                    </div>
                                    <div style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginTop: "0.2rem" }}>
                                        📞 Contact: {selectedProduct.contactNumber}
                                    </div>
                                </div>

                                <div style={{ display: "flex", gap: "0.75rem", marginTop: "1.25rem" }}>
                                    <button
                                        className="btn-sm btn-outline"
                                        style={{ flex: 1, padding: "0.75rem" }}
                                        onClick={() => openInquiryModal(selectedProduct, selectedProduct.seller)}
                                    >
                                        💬 Message Workshop
                                    </button>
                                    <button
                                        className="btn-sm btn-primary"
                                        style={{ flex: 1, padding: "0.75rem" }}
                                        disabled={selectedProduct.quantity <= 0 || selectedProduct.status !== "ACTIVE" || selectedProduct.seller?.id === currentUser?.id}
                                        onClick={() => { setOrderQty(1); setActiveModal("ORDER"); }}
                                    >
                                        {selectedProduct.seller?.id === currentUser?.id
                                            ? "Your Listing"
                                            : selectedProduct.quantity <= 0 || selectedProduct.status !== "ACTIVE"
                                                ? "Out of Stock"
                                                : "🛒 Buy / Reserve Now"}
                                    </button>
                                    <button
                                        className="btn-sm btn-outline"
                                        onClick={() => toggleSaveProduct(selectedProduct)}
                                        title="Save to Watchlist"
                                    >
                                        {savedIds.includes(selectedProduct.id) ? "❤️" : "🤍"}
                                    </button>
                                    <button
                                        className="btn-sm btn-outline"
                                        style={{ color: "var(--danger)", borderColor: "var(--danger)" }}
                                        onClick={() => setActiveModal("REPORT")}
                                        title="Report Listing"
                                    >
                                        🚩
                                    </button>
                                </div>
                            </div>
                        </div>

                        {/* Customer Ratings & Reviews Section */}
                        <div className="reviews-section">
                            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "1rem" }}>
                                <h3>Ratings & Customer Reviews ({productReviews.length})</h3>
                                <button className="btn-sm btn-outline" onClick={() => setActiveModal("REVIEW")}>
                                    ★ Write a Review
                                </button>
                            </div>
                            {productReviews.length === 0 ? (
                                <p style={{ fontSize: "0.875rem", color: "var(--dark-500)" }}>No reviews yet for this listing.</p>
                            ) : productReviews.map(rev => (
                                <div key={rev.id} className="review-card">
                                    <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "0.3rem" }}>
                                        <strong>{rev.customer?.name || "Verified Buyer"}</strong>
                                        <span style={{ color: "#d97706", fontWeight: 700 }}>{"★".repeat(rev.rating)} ({rev.rating}/5)</span>
                                    </div>
                                    <p style={{ fontSize: "0.875rem", color: "var(--dark-800)" }}><strong>Product:</strong> {rev.productReview}</p>
                                    {rev.sellerReview && (
                                        <p style={{ fontSize: "0.825rem", color: "var(--dark-600)", marginTop: "0.2rem" }}><strong>Workshop:</strong> {rev.sellerReview}</p>
                                    )}
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            )}

            {/* MODAL 2: TWO-WAY INQUIRY & CHAT THREAD */}
            {activeModal === "INQUIRE" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "580px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.25rem" }}>
                            Direct Chat with {inquiryRecipient?.shopName || inquiryRecipient?.name || "Workshop"}
                        </h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1rem" }}>
                            Part: <strong>{selectedProduct.title}</strong>
                        </p>

                        {chatMessages.length > 0 && (
                            <div className="chat-thread">
                                {chatMessages.map(m => {
                                    const mine = m.sender?.id === currentUser.id;
                                    return (
                                        <div key={m.id} className={`chat-bubble ${mine ? "mine" : "theirs"}`}>
                                            <div>{m.message}</div>
                                            <div className="chat-meta">{mine ? "You" : m.sender?.name} • {m.inquiryType}</div>
                                        </div>
                                    );
                                })}
                            </div>
                        )}

                        <div style={{ display: "flex", gap: "0.4rem", flexWrap: "wrap", marginBottom: "0.85rem" }}>
                            {[
                                "Is this still available?",
                                "Will it fit my model?",
                                "Can you share a test video?",
                                "Is price negotiable?"
                            ].map(quickQ => (
                                <button
                                    key={quickQ}
                                    type="button"
                                    className="chip-btn"
                                    onClick={() => { document.getElementById("inquiryText").value = quickQ; }}
                                >
                                    "{quickQ}"
                                </button>
                            ))}
                        </div>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            const text = document.getElementById("inquiryText").value;
                            const inqType = document.getElementById("inquiryTypeSelect").value;
                            if (!text || !inquiryRecipient?.id) return;
                            try {
                                const res = await fetch("/api/inquiries", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        productId: selectedProduct.id,
                                        senderId: currentUser.id,
                                        recipientId: inquiryRecipient.id,
                                        inquiryType: inqType,
                                        message: text
                                    })
                                });
                                if (res.ok) {
                                    const savedMsg = await res.json();
                                    setChatMessages(prev => [...prev, savedMsg]);
                                    document.getElementById("inquiryText").value = "";
                                    showToast("Message sent successfully!");
                                    if (viewMode !== "MARKETPLACE") loadDashboardData();
                                }
                            } catch {
                                showToast("Error delivering message");
                            }
                        }}>
                            <div className="form-group">
                                <label>Inquiry Topic</label>
                                <select id="inquiryTypeSelect" className="form-control">
                                    <option value="AVAILABILITY">Availability Confirmation</option>
                                    <option value="FITMENT_CHECK">Model Fitment Check</option>
                                    <option value="PRICE_OFFER">Price / Bulk Offer</option>
                                    <option value="GENERAL">General Inquiry</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Message</label>
                                <textarea id="inquiryText" className="form-control" rows="3" placeholder="Write your message..." required></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                Send Message
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 3: ORDER & CHECKOUT */}
            {activeModal === "ORDER" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "560px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.5rem" }}>Order & Reservation</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1.25rem" }}>
                            Part: <strong>{selectedProduct.title}</strong>
                        </p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            const method = document.getElementById("orderMethod").value;
                            const addr = document.getElementById("orderAddr").value;
                            const qty = Number(document.getElementById("orderQty").value || 1);
                            try {
                                const res = await fetch("/api/orders", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        customerId: currentUser.id,
                                        productId: selectedProduct.id,
                                        quantity: qty,
                                        deliveryMethod: method,
                                        shippingAddress: addr
                                    })
                                });
                                if (res.ok) {
                                    showToast("Order placed successfully! Verified workshop notified.");
                                    setActiveModal(null);
                                    fetchProducts();
                                    refreshNotifications();
                                } else {
                                    const err = await res.json();
                                    showToast(err.error || "Order failed");
                                }
                            } catch {
                                showToast("Failed to place order");
                            }
                        }}>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Unit Price</label>
                                    <div style={{ fontSize: "1.4rem", fontWeight: 800 }}>₹{selectedProduct.price?.toLocaleString()}</div>
                                </div>
                                <div className="form-group">
                                    <label>Quantity (Max {selectedProduct.quantity})</label>
                                    <input
                                        id="orderQty"
                                        type="number"
                                        className="form-control"
                                        min="1"
                                        max={selectedProduct.quantity || 1}
                                        value={orderQty}
                                        onChange={(e) => setOrderQty(Math.max(1, Math.min(selectedProduct.quantity || 1, Number(e.target.value) || 1)))}
                                        required
                                    />
                                </div>
                            </div>
                            <div style={{ background: "var(--dark-50)", border: "1px solid var(--dark-200)", padding: "0.75rem 1rem", borderRadius: "8px", marginBottom: "1rem", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                                <span style={{ fontWeight: 600, color: "var(--dark-700)" }}>Total Payable ({orderQty} item{orderQty > 1 ? "s" : ""})</span>
                                <strong style={{ fontSize: "1.25rem", color: "var(--dark-900)" }}>₹{((selectedProduct.price || 0) * orderQty).toLocaleString()}</strong>
                            </div>
                            <div className="form-group">
                                <label>Fulfillment Option</label>
                                <select id="orderMethod" className="form-control">
                                    <option value="STORE_PICKUP">🏪 Workshop Pickup (Inspect & test in person)</option>
                                    <option value="LOCAL_COURIER">🚚 Local Express Courier / Dispatch</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Delivery Address / Notes</label>
                                <input id="orderAddr" type="text" className="form-control" defaultValue={currentUser.address || "Self pickup at workshop"} required />
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem", marginTop: "0.5rem" }}>
                                Confirm Order & Reserve Part
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 4: WRITE REVIEW */}
            {activeModal === "REVIEW" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "560px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.5rem" }}>Rate & Review</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1rem" }}>
                            {selectedProduct.title}
                        </p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            const rating = document.getElementById("revRating").value;
                            const prodRev = document.getElementById("prodReview").value;
                            const sellerRev = document.getElementById("sellerReview").value;
                            try {
                                const res = await fetch("/api/reviews", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        customerId: currentUser.id,
                                        productId: selectedProduct.id,
                                        rating: Number(rating),
                                        productReview: prodRev,
                                        sellerReview: sellerRev
                                    })
                                });
                                if (res.ok) {
                                    showToast("Review submitted successfully! Thank you for helping the community.");
                                    setActiveModal(null);
                                    if (viewMode === "CUSTOMER_DASHBOARD") loadDashboardData();
                                } else {
                                    const err = await res.json().catch(() => ({}));
                                    showToast(err.error || "Failed to submit review");
                                }
                            } catch {
                                showToast("Error submitting review");
                            }
                        }}>
                            <div className="form-group">
                                <label>Star Rating</label>
                                <select id="revRating" className="form-control">
                                    <option value="5">★★★★★ (5/5) - Excellent & Genuine</option>
                                    <option value="4">★★★★☆ (4/5) - Good Condition</option>
                                    <option value="3">★★★☆☆ (3/5) - Average</option>
                                    <option value="2">★★☆☆☆ (2/5) - Minor Defects</option>
                                    <option value="1">★☆☆☆☆ (1/5) - Unsatisfied</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Product Quality Review</label>
                                <textarea id="prodReview" className="form-control" rows="2" placeholder="Was the part working as described?" required></textarea>
                            </div>
                            <div className="form-group">
                                <label>Seller / Garage Review</label>
                                <textarea id="sellerReview" className="form-control" rows="2" placeholder="How was the garage owner's service & communication?" required></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                Submit Public Review
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 5: REPORT FRAUD / FAKE LISTING */}
            {activeModal === "REPORT" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "560px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.5rem", color: "var(--danger)" }}>Report Listing to Admin</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1rem" }}>
                            Part: <strong>{selectedProduct.title}</strong>
                        </p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            const reason = document.getElementById("repReason").value;
                            const details = document.getElementById("repDetails").value;
                            try {
                                const res = await fetch("/api/reports", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        reporterId: currentUser.id,
                                        productId: selectedProduct.id,
                                        reportedSellerId: selectedProduct.seller?.id,
                                        reason: reason,
                                        details: details
                                    })
                                });
                                if (res.ok) {
                                    showToast("Report submitted to moderation queue. Admin team will review within 24 hours.");
                                    setActiveModal(null);
                                    fetchProducts();
                                } else {
                                    const err = await res.json().catch(() => ({}));
                                    showToast(err.error || "Failed to submit report");
                                }
                            } catch {
                                showToast("Error submitting report");
                            }
                        }}>
                            <div className="form-group">
                                <label>Report Reason</label>
                                <select id="repReason" className="form-control">
                                    <option value="FAKE_LISTING">Fake / Counterfeit Listing</option>
                                    <option value="WRONG_DESCRIPTION">Wrong / Inaccurate Description</option>
                                    <option value="DAMAGED_PRODUCT">Damaged / Non-working Component</option>
                                    <option value="FRAUDULENT_SELLER">Fraudulent / Unresponsive Seller</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Specific Details & Evidence</label>
                                <textarea id="repDetails" className="form-control" rows="3" placeholder="Please explain the issue..." required></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem", background: "var(--danger)" }}>
                                Submit Fraud Report
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 6: AI ASSISTANT (FITMENT + IMAGE PART RECOGNITION) */}
            {activeModal === "AI" && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "640px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.5rem", display: "flex", alignItems: "center", gap: "0.5rem" }}>
                            <span>✨</span> Spare Connect AI Assistant
                        </h3>

                        <div className="dashboard-tabs" style={{ marginBottom: "1.25rem" }}>
                            <button className={`dash-tab-btn ${aiTab === "FITMENT" ? "active" : ""}`} onClick={() => setAiTab("FITMENT")}>
                                🔧 Fitment & Compatibility
                            </button>
                            <button className={`dash-tab-btn ${aiTab === "IMAGE" ? "active" : ""}`} onClick={() => setAiTab("IMAGE")}>
                                📷 Image Part Recognition
                            </button>
                        </div>

                        {aiTab === "FITMENT" ? (
                            <>
                                <form onSubmit={async (e) => {
                                    e.preventDefault();
                                    const model = document.getElementById("aiModel").value;
                                    const part = document.getElementById("aiPart").value;
                                    const partNo = document.getElementById("aiPartNo").value;
                                    setAiLoading(true);
                                    setAiFitmentResult(null);
                                    try {
                                        const res = await fetch("/api/ai/compatibility", {
                                            method: "POST",
                                            headers: { "Content-Type": "application/json" },
                                            body: JSON.stringify({ modelName: model, partName: part, partNumber: partNo, section: section })
                                        });
                                        if (res.ok) {
                                            setAiFitmentResult(await res.json());
                                        } else {
                                            setAiFitmentResult({ error: "Could not check fitment right now." });
                                        }
                                    } catch {
                                        setAiFitmentResult({ error: "Error checking fitment." });
                                    } finally {
                                        setAiLoading(false);
                                    }
                                }}>
                                    <div className="form-group">
                                        <label>Vehicle or Smartphone Model</label>
                                        <input id="aiModel" type="text" className="form-control" placeholder="e.g. Honda City 2013, Yamaha RX100, or iPhone 11" required />
                                    </div>
                                    <div className="form-row">
                                        <div className="form-group">
                                            <label>Spare Part Required</label>
                                            <input id="aiPart" type="text" className="form-control" placeholder="e.g. Clutch, Carburetor, OLED Display" required />
                                        </div>
                                        <div className="form-group">
                                            <label>OEM Part # (Optional)</label>
                                            <input id="aiPartNo" type="text" className="form-control" placeholder="e.g. 22200-RB0-005" />
                                        </div>
                                    </div>
                                    <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }} disabled={aiLoading}>
                                        {aiLoading ? "Checking Compatibility..." : "Check AI Fitment"}
                                    </button>
                                </form>
                                {aiLoading && <div className="spinner" style={{ margin: "1rem auto", width: "32px", height: "32px" }}></div>}
                                {aiFitmentResult && (
                                    aiFitmentResult.error ? (
                                        <p style={{ color: "var(--danger)", marginTop: "1rem" }}>{aiFitmentResult.error}</p>
                                    ) : (
                                        <div style={{ background: aiFitmentResult.compatible ? "#ecfdf5" : "#fffbeb", border: `1px solid ${aiFitmentResult.compatible ? "#10b981" : "#f59e0b"}`, padding: "1rem", borderRadius: "8px", marginTop: "1rem" }}>
                                            <div style={{ fontWeight: 700, color: aiFitmentResult.compatible ? "#065f46" : "#92400e" }}>
                                                {aiFitmentResult.compatible ? "✓ Compatibility Verified" : "⚠️ Compatibility Advisory"} ({Math.round((aiFitmentResult.confidenceScore || 0.8) * 100)}% confidence)
                                            </div>
                                            <p style={{ fontSize: "0.9rem", marginTop: "0.4rem", color: "#1f2937" }}>{aiFitmentResult.explanation}</p>
                                            {aiFitmentResult.matchingProducts && aiFitmentResult.matchingProducts.length > 0 && (
                                                <div style={{ marginTop: "0.75rem", fontSize: "0.85rem" }}>
                                                    <strong>Matching Inventory in Stock:</strong>
                                                    <div style={{ display: "flex", flexDirection: "column", gap: "0.4rem", marginTop: "0.35rem" }}>
                                                        {aiFitmentResult.matchingProducts.map(mp => (
                                                            <div key={mp.id} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", background: "white", padding: "0.5rem 0.75rem", borderRadius: "6px", border: "1px solid var(--dark-200)" }}>
                                                                <div>
                                                                    <strong>{mp.title}</strong> — ₹{mp.price?.toLocaleString()} ({mp.shopName || mp.city})
                                                                </div>
                                                                <button type="button" className="btn-sm btn-outline" onClick={() => openProductDetail(mp)}>View</button>
                                                            </div>
                                                        ))}
                                                    </div>
                                                </div>
                                            )}
                                            {aiFitmentResult.smartSuggestions && aiFitmentResult.smartSuggestions.length > 0 && (
                                                <div style={{ marginTop: "0.75rem", fontSize: "0.85rem" }}>
                                                    <strong>Recommended Related Components:</strong>
                                                    <ul style={{ paddingLeft: "1.2rem", marginTop: "0.25rem" }}>
                                                        {aiFitmentResult.smartSuggestions.map((s, idx) => <li key={idx}>{s}</li>)}
                                                    </ul>
                                                </div>
                                            )}
                                        </div>
                                    )
                                )}
                            </>
                        ) : (
                            <>
                                <form onSubmit={async (e) => {
                                    e.preventDefault();
                                    const fileEl = document.getElementById("aiImageFile");
                                    const hints = document.getElementById("aiImageHints").value;
                                    const file = fileEl?.files?.[0];
                                    const fileName = file?.name || "";
                                    setAiLoading(true);
                                    setAiImageResult(null);
                                    try {
                                        let imageBase64 = "";
                                        let mimeType = file?.type || "";
                                        if (file) {
                                            imageBase64 = await new Promise((resolve) => {
                                                const reader = new FileReader();
                                                reader.onload = () => resolve(typeof reader.result === "string" ? reader.result : "");
                                                reader.onerror = () => resolve("");
                                                reader.readAsDataURL(file);
                                            });
                                        }
                                        const res = await fetch("/api/ai/identify-part", {
                                            method: "POST",
                                            headers: { "Content-Type": "application/json" },
                                            body: JSON.stringify({ imageName: fileName, hints, imageBase64, mimeType })
                                        });
                                        if (res.ok) {
                                            setAiImageResult(await res.json());
                                        } else {
                                            setAiImageResult({ error: "Could not identify part." });
                                        }
                                    } catch {
                                        setAiImageResult({ error: "Error identifying part." });
                                    } finally {
                                        setAiLoading(false);
                                    }
                                }}>
                                    <div className="form-group">
                                        <label>Upload Spare Part Photo</label>
                                        <input
                                            id="aiImageFile"
                                            type="file"
                                            accept="image/*"
                                            className="form-control"
                                            onChange={(e) => {
                                                const f = e.target.files?.[0];
                                                if (f) {
                                                    const r = new FileReader();
                                                    r.onload = () => setAiImagePreview(r.result);
                                                    r.readAsDataURL(f);
                                                } else {
                                                    setAiImagePreview(null);
                                                }
                                            }}
                                        />
                                        {aiImagePreview && (
                                            <img src={aiImagePreview} alt="Uploaded preview" style={{ marginTop: "0.5rem", maxHeight: "140px", borderRadius: "8px", border: "1px solid var(--dark-200)" }} />
                                        )}
                                    </div>
                                    <div className="form-group">
                                        <label>Visual Markings / Part Description</label>
                                        <input id="aiImageHints" type="text" className="form-control" placeholder="e.g. Round metal clutch disc, iPhone OLED connector, Mikuni carburetor" required />
                                    </div>
                                    <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }} disabled={aiLoading}>
                                        {aiLoading ? "Analyzing Part..." : "Identify Part & Find Matches"}
                                    </button>
                                </form>
                                {aiLoading && <div className="spinner" style={{ margin: "1rem auto", width: "32px", height: "32px" }}></div>}
                                {aiImageResult && (
                                    aiImageResult.error ? (
                                        <p style={{ color: "var(--danger)", marginTop: "1rem" }}>{aiImageResult.error}</p>
                                    ) : (
                                        <div style={{ background: "#eff6ff", border: "1px solid #3b82f6", padding: "1rem", borderRadius: "8px", marginTop: "1rem" }}>
                                            <div style={{ fontWeight: 700, color: "#1e40af" }}>
                                                📷 Identified: {aiImageResult.detectedCategory} ({aiImageResult.detectedSection})
                                            </div>
                                            <p style={{ fontSize: "0.9rem", marginTop: "0.35rem" }}>{aiImageResult.summary}</p>
                                            {aiImageResult.matchingProducts && aiImageResult.matchingProducts.length > 0 && (
                                                <div style={{ marginTop: "0.75rem", fontSize: "0.85rem" }}>
                                                    <strong>Similar Parts Available:</strong>
                                                    <div style={{ display: "flex", flexDirection: "column", gap: "0.4rem", marginTop: "0.35rem" }}>
                                                        {aiImageResult.matchingProducts.map(mp => (
                                                            <div key={mp.id} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", background: "white", padding: "0.5rem 0.75rem", borderRadius: "6px", border: "1px solid var(--dark-200)" }}>
                                                                <div>
                                                                    <strong>{mp.title}</strong> — ₹{mp.price?.toLocaleString()}
                                                                </div>
                                                                <button type="button" className="btn-sm btn-outline" onClick={() => openProductDetail(mp)}>View</button>
                                                            </div>
                                                        ))}
                                                    </div>
                                                </div>
                                            )}
                                        </div>
                                    )
                                )}
                            </>
                        )}
                    </div>
                </div>
            )}

            {/* MODAL 7: ADD NEW PRODUCT (SELLER HUB) */}
            {activeModal === "ADD_PRODUCT" && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "700px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.25rem" }}>List Spare Part / Discontinued Product</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1.25rem" }}>
                            Seller: <strong>{currentUser.shopName || currentUser.name}</strong>
                        </p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            try {
                                const res = await fetch("/api/products", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        title: document.getElementById("npTitle").value,
                                        section: document.getElementById("npSection").value,
                                        moduleType: document.getElementById("npModType").value,
                                        category: document.getElementById("npCategory").value,
                                        brand: document.getElementById("npBrand").value,
                                        modelCompatibility: document.getElementById("npModel").value,
                                        partNumber: document.getElementById("npPartNo").value,
                                        description: document.getElementById("npDesc").value,
                                        imageUrl: document.getElementById("npImg").value || "https://images.unsplash.com/photo-1486262715619-67b85e0b08d3?auto=format&fit=crop&w=600&q=80",
                                        condition: document.getElementById("npCondition").value,
                                        workingStatus: document.getElementById("npWorking").value,
                                        damageDetails: document.getElementById("npDamage").value,
                                        repairHistory: document.getElementById("npRepair").value,
                                        price: Number(document.getElementById("npPrice").value),
                                        quantity: Number(document.getElementById("npQty").value),
                                        sellerId: currentUser.id
                                    })
                                });
                                if (res.ok) {
                                    showToast("Product listed live on Spare Connect!");
                                    setActiveModal(null);
                                    loadDashboardData();
                                } else {
                                    const err = await res.json();
                                    showToast(err.error || "Could not create listing");
                                }
                            } catch {
                                showToast("Error creating product listing");
                            }
                        }}>
                            <div className="form-group">
                                <label>Product Name / Listing Title</label>
                                <input id="npTitle" type="text" className="form-control" placeholder="e.g. Royal Enfield Continental GT 650 Fuel Pump" required />
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Section</label>
                                    <select id="npSection" className="form-control" defaultValue={currentUser.sectionType || "AUTOMOTIVE"}>
                                        <option value="AUTOMOTIVE">Automotive Section</option>
                                        <option value="ELECTRONIC">Electronic Section</option>
                                    </select>
                                </div>
                                <div className="form-group">
                                    <label>Inventory Type</label>
                                    <select id="npModType" className="form-control">
                                        <option value="SPARE_PART">⚙️ Regular Spare Part</option>
                                        <option value="DISCONTINUED">🏆 Discontinued / Rare Old Stock</option>
                                    </select>
                                </div>
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Category</label>
                                    <input id="npCategory" type="text" className="form-control" placeholder="e.g. Engine Parts, Mobile Displays, Brakes" required />
                                </div>
                                <div className="form-group">
                                    <label>Brand</label>
                                    <input id="npBrand" type="text" className="form-control" placeholder="e.g. Honda, Apple, Yamaha, Samsung" required />
                                </div>
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Model Fitment / Compatibility</label>
                                    <input id="npModel" type="text" className="form-control" placeholder="e.g. iPhone 12 Pro Max, Pulsar 220 DTS-i" required />
                                </div>
                                <div className="form-group">
                                    <label>OEM Part Number (Optional)</label>
                                    <input id="npPartNo" type="text" className="form-control" placeholder="e.g. 14401-KCC-900" />
                                </div>
                            </div>
                            <div style={{ background: "var(--dark-50)", padding: "1rem", borderRadius: "8px", margin: "1rem 0", border: "1px solid var(--dark-200)" }}>
                                <h4 style={{ fontSize: "0.85rem", textTransform: "uppercase", marginBottom: "0.5rem" }}>
                                    Mandatory Condition & Diagnostics
                                </h4>
                                <div className="form-group">
                                    <label>Condition Classification</label>
                                    <select id="npCondition" className="form-control">
                                        <option value="NEW">New (Unopened / NOS)</option>
                                        <option value="USED_EXCELLENT">Used - Excellent (Near Mint)</option>
                                        <option value="USED_GOOD">Used - Good (Normal Wear)</option>
                                        <option value="USED_FAIR">Used - Fair (Working with Blemishes)</option>
                                        <option value="REFURBISHED">Refurbished (Professionally Overhauled)</option>
                                    </select>
                                </div>
                                <div className="form-row">
                                    <div className="form-group">
                                        <label>Working Status</label>
                                        <input id="npWorking" type="text" className="form-control" placeholder="e.g. 100% Tested Working" required />
                                    </div>
                                    <div className="form-group">
                                        <label>Damage Details</label>
                                        <input id="npDamage" type="text" className="form-control" placeholder="e.g. Minor scratches, zero cracks" required />
                                    </div>
                                </div>
                                <div className="form-group">
                                    <label>Repair History</label>
                                    <input id="npRepair" type="text" className="form-control" placeholder="e.g. Original factory sealed" required />
                                </div>
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Price (₹)</label>
                                    <input id="npPrice" type="number" className="form-control" min="50" required />
                                </div>
                                <div className="form-group">
                                    <label>Quantity Available</label>
                                    <input id="npQty" type="number" className="form-control" min="1" defaultValue="1" required />
                                </div>
                            </div>
                            <div className="form-group">
                                <label>Image URL</label>
                                <input id="npImg" type="url" className="form-control" placeholder="https://images.unsplash.com/..." />
                            </div>
                            <div className="form-group">
                                <label>Detailed Description</label>
                                <textarea id="npDesc" className="form-control" rows="3" placeholder="Provide accurate technical details..."></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                Publish Product to Marketplace
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 8: EDIT PRODUCT (SELLER HUB) */}
            {activeModal === "EDIT_PRODUCT" && selectedProduct && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "580px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.5rem" }}>Edit Inventory Listing</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1rem" }}>{selectedProduct.title}</p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            try {
                                const res = await fetch(`/api/products/${selectedProduct.id}`, {
                                    method: "PUT",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        title: document.getElementById("epTitle").value,
                                        condition: document.getElementById("epCondition").value,
                                        price: Number(document.getElementById("epPrice").value),
                                        quantity: Number(document.getElementById("epQty").value),
                                        workingStatus: document.getElementById("epWorking").value,
                                        damageDetails: document.getElementById("epDamage").value,
                                        repairHistory: document.getElementById("epRepair").value,
                                        description: document.getElementById("epDesc").value
                                    })
                                });
                                if (res.ok) {
                                    showToast("Inventory updated!");
                                    setActiveModal(null);
                                    loadDashboardData();
                                } else {
                                    const err = await res.json().catch(() => ({}));
                                    showToast(err.error || "Failed to update listing");
                                }
                            } catch {
                                showToast("Error updating listing");
                            }
                        }}>
                            <div className="form-group">
                                <label>Listing Title</label>
                                <input id="epTitle" type="text" className="form-control" defaultValue={selectedProduct.title} required />
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Price (₹)</label>
                                    <input id="epPrice" type="number" className="form-control" defaultValue={selectedProduct.price} min="50" required />
                                </div>
                                <div className="form-group">
                                    <label>Quantity Available</label>
                                    <input id="epQty" type="number" className="form-control" defaultValue={selectedProduct.quantity} min="0" required />
                                </div>
                            </div>
                            <div className="form-group">
                                <label>Condition</label>
                                <select id="epCondition" className="form-control" defaultValue={selectedProduct.condition || "USED_GOOD"}>
                                    <option value="NEW">New (Unopened / NOS)</option>
                                    <option value="USED_EXCELLENT">Used - Excellent</option>
                                    <option value="USED_GOOD">Used - Good</option>
                                    <option value="USED_FAIR">Used - Fair</option>
                                    <option value="REFURBISHED">Refurbished</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Working Status</label>
                                <input id="epWorking" type="text" className="form-control" defaultValue={selectedProduct.workingStatus || ""} required />
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Damage Details</label>
                                    <input id="epDamage" type="text" className="form-control" defaultValue={selectedProduct.damageDetails || ""} />
                                </div>
                                <div className="form-group">
                                    <label>Repair History</label>
                                    <input id="epRepair" type="text" className="form-control" defaultValue={selectedProduct.repairHistory || ""} />
                                </div>
                            </div>
                            <div className="form-group">
                                <label>Description</label>
                                <textarea id="epDesc" className="form-control" rows="2" defaultValue={selectedProduct.description || ""}></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                Save Changes
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 9: MOBILE OTP LOGIN */}
            {activeModal === "LOGIN" && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "460px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.25rem" }}>Mobile OTP Login</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1.25rem" }}>
                            Sign in or create an account using your mobile number.
                        </p>

                        {!otpSent ? (
                            <form onSubmit={async (e) => {
                                e.preventDefault();
                                const mob = document.getElementById("loginMobile").value;
                                setOtpMobile(mob);
                                const res = await fetch("/api/auth/send-otp", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({ mobileNumber: mob })
                                });
                                if (res.ok) {
                                    setOtpSent(true);
                                    showToast("OTP sent! Use 123456 for verification.");
                                }
                            }}>
                                <div className="form-group">
                                    <label>Mobile Number</label>
                                    <input id="loginMobile" type="text" className="form-control" defaultValue={otpMobile} placeholder="+919876543210" required />
                                </div>
                                <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                    Send OTP
                                </button>
                            </form>
                        ) : (
                            <form onSubmit={async (e) => {
                                e.preventDefault();
                                const otp = document.getElementById("loginOtp").value;
                                const role = document.getElementById("loginRole").value;
                                const name = document.getElementById("loginName").value;
                                const res = await fetch(`/api/auth/verify-otp?role=${role}&name=${encodeURIComponent(name)}`, {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({ mobileNumber: otpMobile, otpCode: otp })
                                });
                                const data = await res.json();
                                if (res.ok && data.success && data.user) {
                                    setCurrentUser(data.user);
                                    showToast(`Welcome, ${data.user.name}!`);
                                    setActiveModal(null);
                                    if (data.user.role === "GARAGE_OWNER" || data.user.role === "MOBILE_REPAIR_OWNER") {
                                        if (!data.user.shopName) setActiveModal("REGISTER_SHOP");
                                    }
                                } else {
                                    showToast(data.message || "Invalid OTP");
                                }
                            }}>
                                <div className="form-group">
                                    <label>OTP Code (Test OTP: 123456)</label>
                                    <input id="loginOtp" type="text" className="form-control" defaultValue="123456" required />
                                </div>
                                <div className="form-group">
                                    <label>Your Name (Required for new accounts)</label>
                                    <input id="loginName" type="text" className="form-control" placeholder="Full Name" />
                                </div>
                                <div className="form-group">
                                    <label>Account Type (New accounts)</label>
                                    <select id="loginRole" className="form-control">
                                        <option value="CUSTOMER">Customer</option>
                                        <option value="GARAGE_OWNER">Automobile Garage Owner</option>
                                        <option value="MOBILE_REPAIR_OWNER">Mobile Repair Shop Owner</option>
                                    </select>
                                </div>
                                <div style={{ display: "flex", gap: "0.5rem" }}>
                                    <button type="button" className="btn-sm btn-outline" onClick={() => setOtpSent(false)}>
                                        ← Change Number
                                    </button>
                                    <button type="submit" className="btn-sm btn-primary" style={{ flex: 1, padding: "0.75rem" }}>
                                        Verify OTP & Login
                                    </button>
                                </div>
                            </form>
                        )}
                    </div>
                </div>
            )}

            {/* MODAL 10: WORKSHOP / SHOP REGISTRATION */}
            {activeModal === "REGISTER_SHOP" && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "580px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <h3 style={{ marginBottom: "0.25rem" }}>Register / Update Workshop Details</h3>
                        <p style={{ fontSize: "0.85rem", color: "var(--dark-500)", marginBottom: "1rem" }}>
                            Verified workshops earn the trusted badge in search results.
                        </p>

                        <form onSubmit={async (e) => {
                            e.preventDefault();
                            const city = document.getElementById("rsCity").value;
                            const coords = CITY_COORDS[city] || { lat: 19.0760, lng: 72.8777 };
                            try {
                                const res = await fetch("/api/auth/register-shop", {
                                    method: "POST",
                                    headers: { "Content-Type": "application/json" },
                                    body: JSON.stringify({
                                        mobileNumber: currentUser.mobileNumber,
                                        name: currentUser.name,
                                        email: document.getElementById("rsEmail").value,
                                        role: currentUser.role,
                                        shopName: document.getElementById("rsName").value,
                                        shopDescription: document.getElementById("rsDesc").value,
                                        sectionType: document.getElementById("rsSection").value,
                                        address: document.getElementById("rsAddr").value,
                                        city,
                                        state: document.getElementById("rsState").value,
                                        pincode: document.getElementById("rsPin").value,
                                        businessProofUrl: document.getElementById("rsProof").value,
                                        latitude: coords.lat,
                                        longitude: coords.lng
                                    })
                                });
                                const data = await res.json();
                                if (res.ok && data.user) {
                                    setCurrentUser(data.user);
                                    showToast("Workshop details submitted for Admin verification!");
                                    setActiveModal(null);
                                } else {
                                    showToast(data.message || "Could not save workshop profile");
                                }
                            } catch {
                                showToast("Error submitting workshop profile");
                            }
                        }}>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Workshop / Shop Name</label>
                                    <input id="rsName" type="text" className="form-control" defaultValue={currentUser.shopName || ""} placeholder="e.g. Metro Auto Garage" required />
                                </div>
                                <div className="form-group">
                                    <label>Business Email</label>
                                    <input id="rsEmail" type="email" className="form-control" defaultValue={currentUser.email || ""} placeholder="shop@example.com" />
                                </div>
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Section Specialization</label>
                                    <select id="rsSection" className="form-control" defaultValue={currentUser.role === "MOBILE_REPAIR_OWNER" ? "ELECTRONIC" : "AUTOMOTIVE"}>
                                        <option value="AUTOMOTIVE">Automotive Garage</option>
                                        <option value="ELECTRONIC">Mobile & Electronics Repair</option>
                                    </select>
                                </div>
                                <div className="form-group">
                                    <label>City</label>
                                    <select id="rsCity" className="form-control" defaultValue={currentUser.city || "Mumbai"}>
                                        <option value="Mumbai">Mumbai</option>
                                        <option value="Delhi">Delhi</option>
                                        <option value="Bangalore">Bangalore</option>
                                        <option value="Chennai">Chennai</option>
                                        <option value="Pune">Pune</option>
                                    </select>
                                </div>
                            </div>
                            <div className="form-group">
                                <label>Street Address</label>
                                <input id="rsAddr" type="text" className="form-control" defaultValue={currentUser.address || ""} required />
                            </div>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>State</label>
                                    <input id="rsState" type="text" className="form-control" defaultValue={currentUser.state || "Maharashtra"} required />
                                </div>
                                <div className="form-group">
                                    <label>Pincode</label>
                                    <input id="rsPin" type="text" className="form-control" defaultValue={currentUser.pincode || "400001"} required />
                                </div>
                            </div>
                            <div className="form-group">
                                <label>Business Proof / GST / Shop License URL (Optional)</label>
                                <input id="rsProof" type="text" className="form-control" defaultValue={currentUser.businessProofUrl || ""} placeholder="https://..." />
                            </div>
                            <div className="form-group">
                                <label>Workshop Description</label>
                                <textarea id="rsDesc" className="form-control" rows="2" defaultValue={currentUser.shopDescription || ""}></textarea>
                            </div>
                            <button type="submit" className="btn-sm btn-primary" style={{ width: "100%", padding: "0.75rem" }}>
                                Save & Submit for Verification
                            </button>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL 11: NOTIFICATIONS DRAWER */}
            {activeModal === "NOTIFICATIONS" && (
                <div className="modal-backdrop" onClick={() => setActiveModal(null)}>
                    <div className="modal-content" style={{ maxWidth: "520px" }} onClick={e => e.stopPropagation()}>
                        <button className="modal-close-btn" onClick={() => setActiveModal(null)}>✕</button>
                        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "1rem", paddingRight: "2rem" }}>
                            <h3>Notifications</h3>
                            {notifications.length > 0 && (
                                <button
                                    className="reset-btn"
                                    onClick={async () => {
                                        await fetch(`/api/notifications/user/${currentUser.id}/mark-all-read`, { method: "POST" });
                                        refreshNotifications();
                                    }}
                                >
                                    Mark all read
                                </button>
                            )}
                        </div>
                        {notifications.length === 0 ? (
                            <p style={{ color: "var(--dark-500)", padding: "1rem 0" }}>You're all caught up! No notifications yet.</p>
                        ) : (
                            <div style={{ display: "flex", flexDirection: "column", gap: "0.65rem" }}>
                                {notifications.map(n => (
                                    <div
                                        key={n.id}
                                        className="review-card"
                                        style={{ background: n.read ? "var(--dark-50)" : "#eff6ff", borderColor: n.read ? "var(--dark-200)" : "#93c5fd", cursor: n.read ? "default" : "pointer" }}
                                        onClick={async () => {
                                            if (!n.read) {
                                                await fetch(`/api/notifications/${n.id}/read`, { method: "PATCH" });
                                                refreshNotifications();
                                            }
                                        }}
                                    >
                                        <div style={{ display: "flex", justifyContent: "space-between" }}>
                                            <strong>{n.title}</strong>
                                            <span style={{ fontSize: "0.75rem", color: "var(--dark-500)" }}>{n.type} {!n.read ? "• Unread" : ""}</span>
                                        </div>
                                        <p style={{ fontSize: "0.875rem", marginTop: "0.25rem", color: "var(--dark-700)" }}>{n.message}</p>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                </div>
            )}

            {/* Toast Container */}
            <div className="toast-container">
                {toasts.map(t => (
                    <div key={t.id} className="toast">
                        <span>ℹ️</span> {t.msg}
                    </div>
                ))}
            </div>
        </div>
    );
}

// Render using React 18 createRoot
ReactDOM.createRoot(document.getElementById("root")).render(<App />);
