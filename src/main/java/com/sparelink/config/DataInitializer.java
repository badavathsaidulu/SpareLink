package com.sparelink.config;

import com.sparelink.model.*;
import com.sparelink.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InquiryRepository inquiryRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final ReportRepository reportRepository;
    private final NotificationRepository notificationRepository;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           InquiryRepository inquiryRepository,
                           OrderRepository orderRepository,
                           ReviewRepository reviewRepository,
                           ReportRepository reportRepository,
                           NotificationRepository notificationRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.inquiryRepository = inquiryRepository;
        this.orderRepository = orderRepository;
        this.reviewRepository = reviewRepository;
        this.reportRepository = reportRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Already initialized
        }

        System.out.println("Initializing realistic Spare Connect marketplace data...");

        // 1. Admin
        User admin = new User("+919999900000", "Spare Connect Admin", Role.ADMIN);
        admin.setEmail("admin@spareconnect.com");
        admin.setVerificationStatus(VerificationStatus.VERIFIED);
        admin.setCity("Mumbai");
        admin.setAddress("Headquarters, Bandra Kurla Complex");
        admin = userRepository.save(admin);

        // 2. Garage Owners (Automotive)
        User garage1 = new User("+919820112233", "Rajesh Mistry", Role.GARAGE_OWNER);
        garage1.setEmail("shreeramauto@gmail.com");
        garage1.setShopName("Shree Ram Auto Garage & Spares");
        garage1.setShopDescription("Specialized in genuine Japanese & Indian car clutch, engine, and brake spares. 22 years of trust in Mumbai.");
        garage1.setSectionType(SectionType.AUTOMOTIVE);
        garage1.setAddress("Shop 4, Andheri Kurla Road, Near Metro Station, Andheri East");
        garage1.setCity("Mumbai");
        garage1.setState("Maharashtra");
        garage1.setPincode("400069");
        garage1.setLatitude(19.1136);
        garage1.setLongitude(72.8697);
        garage1.setVerificationStatus(VerificationStatus.VERIFIED);
        garage1.setRating(4.9);
        garage1.setTotalRatingsCount(48);
        garage1 = userRepository.save(garage1);

        User garage2 = new User("+919811223344", "Sardar Gurpreet Singh", Role.GARAGE_OWNER);
        garage2.setEmail("nationalmotors.kb@gmail.com");
        garage2.setShopName("National Motor Works & Vintage Spares");
        garage2.setShopDescription("Specialists in classic & discontinued motor vehicle spares (RX100, Maruti 800, Bullet Cast Iron, Premier Padmini).");
        garage2.setSectionType(SectionType.AUTOMOTIVE);
        garage2.setAddress("Plot 12, Hardhyan Singh Road, Karol Bagh");
        garage2.setCity("Delhi");
        garage2.setState("Delhi");
        garage2.setPincode("110005");
        garage2.setLatitude(28.6517);
        garage2.setLongitude(77.1906);
        garage2.setVerificationStatus(VerificationStatus.VERIFIED);
        garage2.setRating(4.8);
        garage2.setTotalRatingsCount(72);
        garage2 = userRepository.save(garage2);

        User garage3 = new User("+919880011223", "Karthik Gowda", Role.GARAGE_OWNER);
        garage3.setEmail("apexspeed.blr@gmail.com");
        garage3.setShopName("Apex Performance Garage");
        garage3.setShopDescription("Multi-brand 2-wheeler and 4-wheeler tuning and suspension overhaul.");
        garage3.setSectionType(SectionType.AUTOMOTIVE);
        garage3.setAddress("80 Feet Road, 4th Block, Koramangala");
        garage3.setCity("Bangalore");
        garage3.setState("Karnataka");
        garage3.setPincode("560034");
        garage3.setLatitude(12.9352);
        garage3.setLongitude(77.6245);
        garage3.setVerificationStatus(VerificationStatus.PENDING); // Pending verification for admin testing
        garage3.setRating(4.6);
        garage3.setTotalRatingsCount(15);
        garage3 = userRepository.save(garage3);

        // 3. Mobile Repair Shop Owners (Electronics)
        User mobile1 = new User("+919702233445", "Vikram Patel", Role.MOBILE_REPAIR_OWNER);
        mobile1.setEmail("ifix.mumbai@gmail.com");
        mobile1.setShopName("iFix Mobile Tech & Display Lab");
        mobile1.setShopDescription("Original OEM extracted displays, certified battery replacements, and logic board micro-soldering.");
        mobile1.setSectionType(SectionType.ELECTRONIC);
        mobile1.setAddress("Shop 18, Ground Floor, Tara Temple Lane, Lamington Road");
        mobile1.setCity("Mumbai");
        mobile1.setState("Maharashtra");
        mobile1.setPincode("400007");
        mobile1.setLatitude(18.9634);
        mobile1.setLongitude(72.8188);
        mobile1.setVerificationStatus(VerificationStatus.VERIFIED);
        mobile1.setRating(4.9);
        mobile1.setTotalRatingsCount(95);
        mobile1 = userRepository.save(mobile1);

        User mobile2 = new User("+919845012345", "Syed Mansoor", Role.MOBILE_REPAIR_OWNER);
        mobile2.setEmail("chipset.sproad@gmail.com");
        mobile2.setShopName("Chipset Solutions & Rare Electronics");
        mobile2.setShopDescription("Hub for rare, vintage, and discontinued mobile boards, camera units, and older smartphone ICs.");
        mobile2.setSectionType(SectionType.ELECTRONIC);
        mobile2.setAddress("2nd Floor, Sadar Patrappa Road (SP Road)");
        mobile2.setCity("Bangalore");
        mobile2.setState("Karnataka");
        mobile2.setPincode("560002");
        mobile2.setLatitude(12.9648);
        mobile2.setLongitude(77.5847);
        mobile2.setVerificationStatus(VerificationStatus.VERIFIED);
        mobile2.setRating(4.7);
        mobile2.setTotalRatingsCount(54);
        mobile2 = userRepository.save(mobile2);

        User mobile3 = new User("+919810998877", "Amit Bansal", Role.MOBILE_REPAIR_OWNER);
        mobile3.setEmail("quickcell.nehru@gmail.com");
        mobile3.setShopName("QuickCell Repair Hub");
        mobile3.setShopDescription("Screen replacements and motherboard swap center.");
        mobile3.setSectionType(SectionType.ELECTRONIC);
        mobile3.setAddress("G-12, Eros Building, Nehru Place");
        mobile3.setCity("Delhi");
        mobile3.setState("Delhi");
        mobile3.setPincode("110019");
        mobile3.setLatitude(28.5492);
        mobile3.setLongitude(77.2528);
        mobile3.setVerificationStatus(VerificationStatus.PENDING); // Pending verification
        mobile3 = userRepository.save(mobile3);

        // 4. Customers
        User customer1 = new User("+919876543210", "Rahul Sharma", Role.CUSTOMER);
        customer1.setEmail("rahul.sharma@gmail.com");
        customer1.setCity("Mumbai");
        customer1.setAddress("Flat 302, Palm Heights, Powai");
        customer1.setLatitude(19.1176);
        customer1.setLongitude(72.9060);
        customer1.setVerificationStatus(VerificationStatus.VERIFIED);
        customer1 = userRepository.save(customer1);

        User customer2 = new User("+919876543211", "Priya Verma", Role.CUSTOMER);
        customer2.setEmail("priya.verma@gmail.com");
        customer2.setCity("Bangalore");
        customer2.setAddress("12th Main, Indiranagar");
        customer2.setLatitude(12.9784);
        customer2.setLongitude(77.6408);
        customer2.setVerificationStatus(VerificationStatus.VERIFIED);
        customer2 = userRepository.save(customer2);

        // 5. Automotive Products
        // A. Automotive Spare Parts
        Product p1 = new Product();
        p1.setTitle("Honda City (2012-2016) Genuine Clutch & Pressure Plate Kit");
        p1.setSection(SectionType.AUTOMOTIVE);
        p1.setModuleType(ModuleType.SPARE_PART);
        p1.setCategory("Clutch Parts");
        p1.setBrand("Honda");
        p1.setModelCompatibility("Honda City 4th Gen / 3rd Gen (1.5L i-VTEC)");
        p1.setPartNumber("22200-RB0-005");
        p1.setDescription("Original FCC/Exedy clutch friction disc and pressure plate removed from a low-mileage 2014 Honda City. Friction lining is at 88% thickness. Completely degreased, inspected on hydraulic press, and 100% true.");
        p1.setImageUrl("https://images.unsplash.com/photo-1486262715619-67b85e0b08d3?auto=format&fit=crop&w=800&q=80");
        p1.setCondition(ProductCondition.USED_EXCELLENT);
        p1.setWorkingStatus("100% Tested Working & Balanced");
        p1.setDamageDetails("Minor cosmetic surface patina on outer cover; zero warpage; teeth intact");
        p1.setRepairHistory("Never refurbished; original factory assembly");
        p1.setPrice(3850.0);
        p1.setQuantity(2);
        p1.setSeller(garage1);
        p1.setSellerName(garage1.getName());
        p1.setShopName(garage1.getShopName());
        p1.setContactNumber(garage1.getMobileNumber());
        p1.setLocation(garage1.getAddress());
        p1.setCity(garage1.getCity());
        p1.setLatitude(garage1.getLatitude());
        p1.setLongitude(garage1.getLongitude());
        p1.setStatus(ProductStatus.ACTIVE);
        p1 = productRepository.save(p1);

        Product p2 = new Product();
        p2.setTitle("Royal Enfield Classic 350 Bybre Front Disc Brake Caliper");
        p2.setSection(SectionType.AUTOMOTIVE);
        p2.setModuleType(ModuleType.SPARE_PART);
        p2.setCategory("Brake Parts");
        p2.setBrand("Royal Enfield");
        p2.setModelCompatibility("Royal Enfield Classic 350 / 500, Bullet 350, Thunderbird");
        p2.setPartNumber("RE-CAL-8832");
        p2.setDescription("Authentic Bybre double-piston brake caliper assembly with fresh seals and 90% semi-metallic brake pads installed. Flushed and pressure bench-tested.");
        p2.setImageUrl("https://images.unsplash.com/photo-1558981403-c5f9899a28bc?auto=format&fit=crop&w=800&q=80");
        p2.setCondition(ProductCondition.REFURBISHED);
        p2.setWorkingStatus("Pressure bench-tested to 120 PSI, leak-free");
        p2.setDamageDetails("Clean exterior, slight paint wear around mounting bolt holes");
        p2.setRepairHistory("Full piston O-ring rebuild done using OEM Brembo/Bybre seal kit");
        p2.setPrice(1650.0);
        p2.setQuantity(3);
        p2.setSeller(garage1);
        p2.setSellerName(garage1.getName());
        p2.setShopName(garage1.getShopName());
        p2.setContactNumber(garage1.getMobileNumber());
        p2.setLocation(garage1.getAddress());
        p2.setCity(garage1.getCity());
        p2.setLatitude(garage1.getLatitude());
        p2.setLongitude(garage1.getLongitude());
        p2.setStatus(ProductStatus.ACTIVE);
        productRepository.save(p2);

        Product p3 = new Product();
        p3.setTitle("Maruti Suzuki Swift / Dzire DDiS Starter Motor (Denso/Lucas)");
        p3.setSection(SectionType.AUTOMOTIVE);
        p3.setModuleType(ModuleType.SPARE_PART);
        p3.setCategory("Electrical Components");
        p3.setBrand("Maruti Suzuki");
        p3.setModelCompatibility("Swift 1.3 Diesel, Dzire, Ertiga, Ritz (2011-2018)");
        p3.setPartNumber("31100M86J00");
        p3.setDescription("Heavy-duty high-torque starter motor. Carbon brushes at 80% life, solenoid kicks strong and cleanly.");
        p3.setImageUrl("https://images.unsplash.com/photo-1580273916550-e323be2ae537?auto=format&fit=crop&w=800&q=80");
        p3.setCondition(ProductCondition.USED_GOOD);
        p3.setWorkingStatus("Spins clean on 12V test bench, instant solenoid engagement");
        p3.setDamageDetails("Grease marks on outer shell; electrical connector pin straight");
        p3.setRepairHistory("Cleaned and lubricated planetary gears");
        p3.setPrice(2800.0);
        p3.setQuantity(1);
        p3.setSeller(garage2);
        p3.setSellerName(garage2.getName());
        p3.setShopName(garage2.getShopName());
        p3.setContactNumber(garage2.getMobileNumber());
        p3.setLocation(garage2.getAddress());
        p3.setCity(garage2.getCity());
        p3.setLatitude(garage2.getLatitude());
        p3.setLongitude(garage2.getLongitude());
        p3.setStatus(ProductStatus.ACTIVE);
        productRepository.save(p3);

        // B. Discontinued Automotive Products
        Product p4 = new Product();
        p4.setTitle("Yamaha RX100 Original Mikuni Japan Carburetor (Rare NOS)");
        p4.setSection(SectionType.AUTOMOTIVE);
        p4.setModuleType(ModuleType.DISCONTINUED);
        p4.setCategory("Engine Parts");
        p4.setBrand("Yamaha");
        p4.setModelCompatibility("Yamaha RX100 (1985-1996), RXG, RX135 (4-Speed)");
        p4.setPartNumber("137-14101-01 (Mikuni VM20SS)");
        p4.setDescription("Extremely rare vintage stock! 100% Genuine Made in Japan Mikuni carburetor with factory stamping. New Old Stock found in unused inventory of closed authorized dealership. Needle, float, and brass jets 100% pristine.");
        p4.setImageUrl("https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?auto=format&fit=crop&w=800&q=80");
        p4.setCondition(ProductCondition.NEW);
        p4.setWorkingStatus("Brand New Unused Old Inventory");
        p4.setDamageDetails("None; original box has slight age shelf wear");
        p4.setRepairHistory("Factory original sealed, untouched");
        p4.setPrice(4999.0);
        p4.setQuantity(2);
        p4.setSeller(garage2);
        p4.setSellerName(garage2.getName());
        p4.setShopName(garage2.getShopName());
        p4.setContactNumber(garage2.getMobileNumber());
        p4.setLocation(garage2.getAddress());
        p4.setCity(garage2.getCity());
        p4.setLatitude(garage2.getLatitude());
        p4.setLongitude(garage2.getLongitude());
        p4.setStatus(ProductStatus.ACTIVE);
        productRepository.save(p4);

        Product p5 = new Product();
        p5.setTitle("Maruti 800 (SB308) Lucas-TVS Electronic Distributor Kit");
        p5.setSection(SectionType.AUTOMOTIVE);
        p5.setModuleType(ModuleType.DISCONTINUED);
        p5.setCategory("Electrical Components");
        p5.setBrand("Maruti Suzuki");
        p5.setModelCompatibility("Maruti 800 Carburetor models (1986-2000), Omni Carb");
        p5.setPartNumber("33100-84010");
        p5.setDescription("Discontinued electronic ignition distributor. Solves point-condenser misfiring issues permanently on vintage Maruti 800s. Includes rotor arm and vacuum advance diaphragm.");
        p5.setImageUrl("https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80");
        p5.setCondition(ProductCondition.USED_EXCELLENT);
        p5.setWorkingStatus("Vacuum advance holds 20 inHg; optical pickup tested on oscilloscope");
        p5.setDamageDetails("Small oxidation specks on aluminium body");
        p5.setRepairHistory("Cleaned and re-greased centrifugal advance weights");
        p5.setPrice(3200.0);
        p5.setQuantity(1);
        p5.setSeller(garage2);
        p5.setSellerName(garage2.getName());
        p5.setShopName(garage2.getShopName());
        p5.setContactNumber(garage2.getMobileNumber());
        p5.setLocation(garage2.getAddress());
        p5.setCity(garage2.getCity());
        p5.setLatitude(garage2.getLatitude());
        p5.setLongitude(garage2.getLongitude());
        p5.setStatus(ProductStatus.ACTIVE);
        productRepository.save(p5);

        // 6. Electronic Products
        // A. Electronic Spare Parts
        Product e1 = new Product();
        e1.setTitle("iPhone 11 Original OLED Display Assembly (True Tone Transfer Ready)");
        e1.setSection(SectionType.ELECTRONIC);
        e1.setModuleType(ModuleType.SPARE_PART);
        e1.setCategory("Mobile Displays");
        e1.setBrand("Apple");
        e1.setModelCompatibility("iPhone 11 (6.1 inch, Model A2111, A2223, A2221)");
        e1.setPartNumber("APL-IP11-DSP-OEM");
        e1.setDescription("Authentic extracted Apple Liquid Retina / OLED panel with touch digitizer. Polarizer is 100% scratch-free. Eeprom serial chip is receptive to True Tone programming.");
        e1.setImageUrl("https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?auto=format&fit=crop&w=800&q=80");
        e1.setCondition(ProductCondition.USED_EXCELLENT);
        e1.setWorkingStatus("100% Touch Responsive, No Dead Pixels or Backlight Bleed");
        e1.setDamageDetails("Extremely faint hairline mark near bezel corner; invisible when powered on");
        e1.setRepairHistory("Original glass, never refurbished or refurbished glass laminated");
        e1.setPrice(3499.0);
        e1.setQuantity(4);
        e1.setSeller(mobile1);
        e1.setSellerName(mobile1.getName());
        e1.setShopName(mobile1.getShopName());
        e1.setContactNumber(mobile1.getMobileNumber());
        e1.setLocation(mobile1.getAddress());
        e1.setCity(mobile1.getCity());
        e1.setLatitude(mobile1.getLatitude());
        e1.setLongitude(mobile1.getLongitude());
        e1.setStatus(ProductStatus.ACTIVE);
        e1 = productRepository.save(e1);

        Product e2 = new Product();
        e2.setTitle("Samsung Galaxy S20 Ultra 5000mAh Battery (OEM Cell w/ BMS)");
        e2.setSection(SectionType.ELECTRONIC);
        e2.setModuleType(ModuleType.SPARE_PART);
        e2.setCategory("Batteries");
        e2.setBrand("Samsung");
        e2.setModelCompatibility("Samsung Galaxy S20 Ultra 5G (SM-G988B, SM-G988U)");
        e2.setPartNumber("EB-BG988ABY");
        e2.setDescription("New original grade battery pack with onboard protection circuit module (PCM/BMS). Cycles: 0. Fast 45W charging verified.");
        e2.setImageUrl("https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?auto=format&fit=crop&w=800&q=80");
        e2.setCondition(ProductCondition.NEW);
        e2.setWorkingStatus("100% Health (5000mAh measured via tester)");
        e2.setDamageDetails("None; brand new cell with adhesive pull tabs");
        e2.setRepairHistory("Fresh manufacturing stock");
        e2.setPrice(1450.0);
        e2.setQuantity(6);
        e2.setSeller(mobile1);
        e2.setSellerName(mobile1.getName());
        e2.setShopName(mobile1.getShopName());
        e2.setContactNumber(mobile1.getMobileNumber());
        e2.setLocation(mobile1.getAddress());
        e2.setCity(mobile1.getCity());
        e2.setLatitude(mobile1.getLatitude());
        e2.setLongitude(mobile1.getLongitude());
        e2.setStatus(ProductStatus.ACTIVE);
        productRepository.save(e2);

        Product e3 = new Product();
        e3.setTitle("OnePlus 7 Pro 48MP Triple Rear Camera Module Unit");
        e3.setSection(SectionType.ELECTRONIC);
        e3.setModuleType(ModuleType.SPARE_PART);
        e3.setCategory("Cameras");
        e3.setBrand("OnePlus");
        e3.setModelCompatibility("OnePlus 7 Pro (GM1910, GM1911, GM1913, GM1917)");
        e3.setPartNumber("OP-7P-CAM-3X");
        e3.setDescription("Original Sony IMX586 48MP main sensor + 3x telephoto + 16MP ultra-wide assembly. OIS (Optical Image Stabilization) is rock steady with zero jitter.");
        e3.setImageUrl("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=800&q=80");
        e3.setCondition(ProductCondition.USED_EXCELLENT);
        e3.setWorkingStatus("Tested laser autofocus, 4K 60FPS video, OIS motor steady");
        e3.setDamageDetails("None; camera lenses crystal clear");
        e3.setRepairHistory("Extracted from device with water damaged charging port");
        e3.setPrice(1890.0);
        e3.setQuantity(2);
        e3.setSeller(mobile2);
        e3.setSellerName(mobile2.getName());
        e3.setShopName(mobile2.getShopName());
        e3.setContactNumber(mobile2.getMobileNumber());
        e3.setLocation(mobile2.getAddress());
        e3.setCity(mobile2.getCity());
        e3.setLatitude(mobile2.getLatitude());
        e3.setLongitude(mobile2.getLongitude());
        e3.setStatus(ProductStatus.ACTIVE);
        productRepository.save(e3);

        // B. Discontinued Electronic Products
        Product e4 = new Product();
        e4.setTitle("Nokia Lumia 1020 41MP PureView Camera Sensor Unit (NOS Discontinued)");
        e4.setSection(SectionType.ELECTRONIC);
        e4.setModuleType(ModuleType.DISCONTINUED);
        e4.setCategory("Cameras");
        e4.setBrand("Nokia");
        e4.setModelCompatibility("Nokia Lumia 1020 (RM-875, RM-877)");
        e4.setPartNumber("NOK-L1020-41MP");
        e4.setDescription("Iconic piece of mobile photography history! Original 41-megapixel 1/1.5\" BSI sensor with Carl Zeiss 6-lens optics and Xenon mechanical shutter actuator. Discontinued new old stock from Nokia service inventory.");
        e4.setImageUrl("https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=800&q=80");
        e4.setCondition(ProductCondition.NEW);
        e4.setWorkingStatus("Tested and shutter mechanism verified");
        e4.setDamageDetails("None; anti-static bag packaging");
        e4.setRepairHistory("Unopened factory stock");
        e4.setPrice(2800.0);
        e4.setQuantity(1);
        e4.setSeller(mobile2);
        e4.setSellerName(mobile2.getName());
        e4.setShopName(mobile2.getShopName());
        e4.setContactNumber(mobile2.getMobileNumber());
        e4.setLocation(mobile2.getAddress());
        e4.setCity(mobile2.getCity());
        e4.setLatitude(mobile2.getLatitude());
        e4.setLongitude(mobile2.getLongitude());
        e4.setStatus(ProductStatus.ACTIVE);
        productRepository.save(e4);

        Product e5 = new Product();
        e5.setTitle("Google Nexus 5 (LG-D821) 32GB Tested Working Motherboard");
        e5.setSection(SectionType.ELECTRONIC);
        e5.setModuleType(ModuleType.DISCONTINUED);
        e5.setCategory("Motherboards");
        e5.setBrand("Google");
        e5.setModelCompatibility("LG Nexus 5 (D820, D821)");
        e5.setPartNumber("EAX65383301");
        e5.setDescription("Classic Nexus 5 motherboard in 100% operational condition. Snapdragon 800, 2GB RAM, 32GB eMMC with clean IMEI. Boots directly into Android 6.0 Marshmallow / LineageOS.");
        e5.setImageUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80");
        e5.setCondition(ProductCondition.USED_EXCELLENT);
        e5.setWorkingStatus("Tested WiFi, Cellular 4G, Audio, Charging, and Touch");
        e5.setDamageDetails("None; no corrosion or burnt components");
        e5.setRepairHistory("Power switch micro-switch freshly replaced (prevents bootloop)");
        e5.setPrice(1950.0);
        e5.setQuantity(2);
        e5.setSeller(mobile2);
        e5.setSellerName(mobile2.getName());
        e5.setShopName(mobile2.getShopName());
        e5.setContactNumber(mobile2.getMobileNumber());
        e5.setLocation(mobile2.getAddress());
        e5.setCity(mobile2.getCity());
        e5.setLatitude(mobile2.getLatitude());
        e5.setLongitude(mobile2.getLongitude());
        e5.setStatus(ProductStatus.ACTIVE);
        productRepository.save(e5);

        // 7. Inquiries / Messages
        InquiryMessage m1 = new InquiryMessage(
                p1, customer1, garage1, InquiryType.FITMENT_CHECK,
                "Hello Rajesh Bhai, does this Honda City clutch kit include the release bearing and alignment tool?"
        );
        inquiryRepository.save(m1);

        InquiryMessage m2 = new InquiryMessage(
                p1, garage1, customer1, InquiryType.FITMENT_CHECK,
                "Namaste Rahul ji! Yes, we include the OEM release bearing in this package. You also get 30 days testing warranty from our garage."
        );
        inquiryRepository.save(m2);

        InquiryMessage m3 = new InquiryMessage(
                e1, customer1, mobile1, InquiryType.AVAILABILITY,
                "Is this original Apple OLED or aftermarket incell? Can you program True Tone if I bring my old screen?"
        );
        inquiryRepository.save(m3);

        InquiryMessage m4 = new InquiryMessage(
                e1, mobile1, customer1, InquiryType.AVAILABILITY,
                "Yes 100% original pulled screen! Bring your old screen or share the cover board number and we will copy the True Tone EEPROM code for free."
        );
        inquiryRepository.save(m4);

        // 8. Order
        Order o1 = new Order();
        o1.setOrderNumber("SP-849201");
        o1.setCustomer(customer1);
        o1.setProduct(p1);
        o1.setSeller(garage1);
        o1.setQuantity(1);
        o1.setUnitPrice(p1.getPrice());
        o1.setTotalAmount(p1.getPrice());
        o1.setStatus(OrderStatus.COMPLETED);
        o1.setDeliveryMethod(DeliveryMethod.STORE_PICKUP);
        o1.setShippingAddress("Self Pickup at Shree Ram Auto Garage, Andheri East");
        o1.setNotes("Inspected in person; fitted on Honda City 2013 model");
        orderRepository.save(o1);

        // 9. Reviews
        Review r1 = new Review(
                p1, garage1, customer1, 5,
                "Fitted this clutch set on my 2013 Honda City last week. The pedal is feather soft and zero shuddering. Genuine garage owner who knows what he is selling!",
                "Rajesh ji was very cooperative and even showed the thickness with vernier caliper before handing over. Highly recommended garage!"
        );
        reviewRepository.save(r1);

        Review r2 = new Review(
                e1, mobile1, customer1, 5,
                "The screen is genuine OEM with deep OLED blacks. True Tone worked immediately after transferring code.",
                "Fast response, accurate description, safe packaging."
        );
        reviewRepository.save(r2);

        // 10. Sample Dispute/Report for Admin
        Report rep1 = new Report(
                p3, garage2, customer2, ReportReason.WRONG_DESCRIPTION,
                "Starter motor label states Denso but casing has TVS stamping. Wanted clarification from admin team."
        );
        reportRepository.save(rep1);

        // 11. Notifications
        notificationRepository.save(new Notification(
                customer1,
                "Order Completed Successfully",
                "Your pickup for Honda City Genuine Clutch Kit was completed. Please leave a review!",
                "/orders/1",
                NotificationType.ORDER_UPDATE
        ));

        notificationRepository.save(new Notification(
                garage1,
                "New Customer Inquiry",
                "Rahul Sharma sent an inquiry regarding your clutch kit listing.",
                "/inquiries?productId=" + p1.getId(),
                NotificationType.INQUIRY_RECEIVED
        ));

        System.out.println("Spare Connect marketplace seed data successfully created!");
    }
}
