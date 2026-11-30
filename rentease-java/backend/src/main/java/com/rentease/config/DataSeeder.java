package com.rentease.config;

import com.rentease.entity.*;
import com.rentease.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final BookingRepository bookingRepository;
    private final LeaseRepository leaseRepository;
    private final BillRepository billRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User admin = getOrCreate("admin@rentease.com", "RentEase Admin", "9876500001", Role.ADMIN, "Admin@123");
        User owner = getOrCreate("owner@rentease.com", "Vikram Malhotra", "9876500002", Role.PROPERTY_OWNER, "Owner@123");
        User manager = getOrCreate("manager@rentease.com", "Neha Kapoor", "9876500003", Role.PROPERTY_MANAGER, "Manager@123");
        User tenant1 = getOrCreate("tenant@rentease.com", "Amit Patil", "9876500004", Role.TENANT, "Tenant@123");
        User tenant2 = getOrCreate("sneha.tenant@rentease.com", "Sneha Reddy", "9876500005", Role.TENANT, "Tenant@123");

        boolean isFreshDatabase = propertyRepository.count() == 0;

        Property skyline = propertyRepository.findByName("Skyline Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Skyline Residency").description("Modern 2BHK apartment with city views, close to IT parks.")
                    .propertyType(PropertyType.APARTMENT).address("Plot 14, Baner Road").city("Pune").state("Maharashtra")
                    .pincode("411045").monthlyRent(new BigDecimal("28000")).securityDeposit(new BigDecimal("84000"))
                    .bedrooms(2).bathrooms(2).area(1050.0).amenities("Lift,Parking,Power Backup,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_skyline_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_skyline_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property greenPark = propertyRepository.findByName("Green Park Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Green Park Villa").description("Spacious independent villa with a private garden.")
                    .propertyType(PropertyType.VILLA).address("12 Whitefield Main Road").city("Bengaluru").state("Karnataka")
                    .pincode("560066").monthlyRent(new BigDecimal("55000")).securityDeposit(new BigDecimal("165000"))
                    .bedrooms(3).bathrooms(3).area(1800.0).amenities("Garden,Parking,Power Backup")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_greenpark_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_greenpark_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p3 = propertyRepository.findByName("Comfort PG for Working Women").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Comfort PG for Working Women").description("Fully furnished PG with meals included.")
                    .propertyType(PropertyType.PG).address("45 Anna Nagar").city("Chennai").state("Tamil Nadu")
                    .pincode("600040").monthlyRent(new BigDecimal("9500")).securityDeposit(new BigDecimal("19000"))
                    .bedrooms(1).bathrooms(1).area(180.0).amenities("WiFi,Meals,Laundry,Security")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_comfortpg_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_comfortpg_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p4 = propertyRepository.findByName("Lakeview Studio Suites").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Lakeview Studio Suites").description("Compact studio apartment overlooking Powai Lake, ideal for young professionals.")
                    .propertyType(PropertyType.STUDIO).address("Hiranandani Gardens").city("Mumbai").state("Maharashtra")
                    .pincode("400076").monthlyRent(new BigDecimal("32000")).securityDeposit(new BigDecimal("96000"))
                    .bedrooms(1).bathrooms(1).area(450.0).amenities("Lift,Gym,Security,Power Backup")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_lakeview_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_lakeview_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p5 = propertyRepository.findByName("Heritage Bungalow").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Heritage Bungalow").description("Colonial-era 4BHK independent house with a large courtyard.")
                    .propertyType(PropertyType.HOUSE).address("Civil Lines").city("Nagpur").state("Maharashtra")
                    .pincode("440001").monthlyRent(new BigDecimal("38000")).securityDeposit(new BigDecimal("114000"))
                    .bedrooms(4).bathrooms(3).area(2400.0).amenities("Garden,Parking,Servant Quarters")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_heritage_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_heritage_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_heritage_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p6 = propertyRepository.findByName("Cyber Heights Apartment").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Cyber Heights Apartment").description("3BHK high-rise apartment minutes from the tech corridor.")
                    .propertyType(PropertyType.APARTMENT).address("HITEC City").city("Hyderabad").state("Telangana")
                    .pincode("500081").monthlyRent(new BigDecimal("42000")).securityDeposit(new BigDecimal("126000"))
                    .bedrooms(3).bathrooms(2).area(1600.0).amenities("Swimming Pool,Gym,Lift,Parking,Clubhouse")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_cyberheights_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_cyberheights_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p7 = propertyRepository.findByName("Riverside Commercial Suite").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Riverside Commercial Suite").description("Ground-floor commercial space suited for a retail outlet or clinic.")
                    .propertyType(PropertyType.COMMERCIAL).address("MG Road").city("Kochi").state("Kerala")
                    .pincode("682016").monthlyRent(new BigDecimal("60000")).securityDeposit(new BigDecimal("180000"))
                    .bedrooms(0).bathrooms(1).area(900.0).amenities("Parking,Power Backup,Security")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_riversidecomm_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_riversidecomm_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p8 = propertyRepository.findByName("Sunrise Homes 2BHK").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Sunrise Homes 2BHK").description("Family-friendly gated community apartment near top schools.")
                    .propertyType(PropertyType.APARTMENT).address("Vaishali Nagar").city("Jaipur").state("Rajasthan")
                    .pincode("302021").monthlyRent(new BigDecimal("18000")).securityDeposit(new BigDecimal("54000"))
                    .bedrooms(2).bathrooms(2).area(1100.0).amenities("Parking,Park,Security,Lift")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_sunrisehomes_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_sunrisehomes_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p9 = propertyRepository.findByName("Palm Grove Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Palm Grove Villa").description("Premium 4BHK villa with a private pool, gated community.")
                    .propertyType(PropertyType.VILLA).address("ECR Road").city("Chennai").state("Tamil Nadu")
                    .pincode("600119").monthlyRent(new BigDecimal("75000")).securityDeposit(new BigDecimal("225000"))
                    .bedrooms(4).bathrooms(4).area(3200.0).amenities("Swimming Pool,Garden,Parking,Security,Clubhouse")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_palmgrove_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_palmgrove_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p10 = propertyRepository.findByName("Metro View 1BHK").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Metro View 1BHK").description("Cozy 1BHK just 5 minutes from the metro station.")
                    .propertyType(PropertyType.APARTMENT).address("Rajouri Garden").city("Delhi").state("Delhi")
                    .pincode("110027").monthlyRent(new BigDecimal("22000")).securityDeposit(new BigDecimal("66000"))
                    .bedrooms(1).bathrooms(1).area(600.0).amenities("Lift,Power Backup,Security")
                    .furnishing("Semi-Furnished").parking(false).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_metroview_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_metroview_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p11 = propertyRepository.findByName("Salt Lake Executive PG").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Salt Lake Executive PG").description("Premium PG for working professionals with AC rooms.")
                    .propertyType(PropertyType.PG).address("Salt Lake Sector 5").city("Kolkata").state("West Bengal")
                    .pincode("700091").monthlyRent(new BigDecimal("11000")).securityDeposit(new BigDecimal("22000"))
                    .bedrooms(1).bathrooms(1).area(200.0).amenities("WiFi,AC,Meals,Laundry,Security")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_saltlakepg_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_saltlakepg_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p12 = propertyRepository.findByName("Whitefield Tech Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Whitefield Tech Residency").description("3BHK apartment popular with tech professionals, close to major IT campuses.")
                    .propertyType(PropertyType.APARTMENT).address("ITPL Main Road").city("Bengaluru").state("Karnataka")
                    .pincode("560066").monthlyRent(new BigDecimal("48000")).securityDeposit(new BigDecimal("144000"))
                    .bedrooms(3).bathrooms(3).area(1500.0).amenities("Gym,Lift,Parking,Power Backup,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_whitefieldtech_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_whitefieldtech_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_whitefieldtech_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p13 = propertyRepository.findByName("Riverside Cottage").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Riverside Cottage").description("Peaceful 2BHK cottage near the riverfront, great for a quiet lifestyle.")
                    .propertyType(PropertyType.HOUSE).address("Riverside Road").city("Ahmedabad").state("Gujarat")
                    .pincode("380009").monthlyRent(new BigDecimal("20000")).securityDeposit(new BigDecimal("60000"))
                    .bedrooms(2).bathrooms(1).area(950.0).amenities("Garden,Parking")
                    .furnishing("Unfurnished").parking(true).available(false).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_riversidecottage_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_riversidecottage_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_riversidecottage_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p14 = propertyRepository.findByName("Business Bay Studio").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Business Bay Studio").description("Fully-furnished studio ideal for short-to-medium term corporate stays.")
                    .propertyType(PropertyType.STUDIO).address("Viman Nagar").city("Pune").state("Maharashtra")
                    .pincode("411014").monthlyRent(new BigDecimal("26000")).securityDeposit(new BigDecimal("78000"))
                    .bedrooms(1).bathrooms(1).area(500.0).amenities("WiFi,Lift,Power Backup,Security")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_businessbay_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_businessbay_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_businessbay_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p15 = propertyRepository.findByName("Orchid Apartments").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Orchid Apartments").description("Well-maintained 2BHK society apartment with kids' play area.")
                    .propertyType(PropertyType.APARTMENT).address("Kharadi").city("Pune").state("Maharashtra")
                    .pincode("411014").monthlyRent(new BigDecimal("24000")).securityDeposit(new BigDecimal("72000"))
                    .bedrooms(2).bathrooms(2).area(1000.0).amenities("Lift,Parking,Play Area,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_orchidapts_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_orchidapts_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_orchidapts_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p16 = propertyRepository.findByName("Maple Court 3BHK").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Maple Court 3BHK").description("Elegant 3BHK apartment in a quiet residential enclave.")
                    .propertyType(PropertyType.APARTMENT).address("Koregaon Park").city("Pune").state("Maharashtra")
                    .pincode("411001").monthlyRent(new BigDecimal("40000")).securityDeposit(new BigDecimal("120000"))
                    .bedrooms(3).bathrooms(3).area(1450.0).amenities("Lift,Parking,Gym,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_maplecourt_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_maplecourt_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p17 = propertyRepository.findByName("Sea Breeze Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Sea Breeze Villa").description("3BHK beachside villa with a private garden and sea view.")
                    .propertyType(PropertyType.VILLA).address("Candolim Beach Road").city("Panaji").state("Goa")
                    .pincode("403515").monthlyRent(new BigDecimal("65000")).securityDeposit(new BigDecimal("195000"))
                    .bedrooms(3).bathrooms(3).area(2200.0).amenities("Garden,Parking,Sea View,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_seabreezevilla_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_seabreezevilla_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p18 = propertyRepository.findByName("Pine Hill Cottage").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Pine Hill Cottage").description("Charming hillside cottage with mountain views, great for a peaceful retreat.")
                    .propertyType(PropertyType.HOUSE).address("Mall Road").city("Shimla").state("Himachal Pradesh")
                    .pincode("171001").monthlyRent(new BigDecimal("28000")).securityDeposit(new BigDecimal("84000"))
                    .bedrooms(2).bathrooms(2).area(1100.0).amenities("Garden,Parking,Mountain View")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_pinehillcottage_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_pinehillcottage_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p19 = propertyRepository.findByName("City Center Loft").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("City Center Loft").description("Contemporary loft-style 1BHK in the heart of downtown.")
                    .propertyType(PropertyType.STUDIO).address("Connaught Place").city("Delhi").state("Delhi")
                    .pincode("110001").monthlyRent(new BigDecimal("35000")).securityDeposit(new BigDecimal("105000"))
                    .bedrooms(1).bathrooms(1).area(550.0).amenities("Lift,Power Backup,Security,Gym")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_citycenterloft_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_citycenterloft_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p20 = propertyRepository.findByName("Greenwood Boys PG").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Greenwood Boys PG").description("Budget-friendly PG for students and working men.")
                    .propertyType(PropertyType.PG).address("Kothrud").city("Pune").state("Maharashtra")
                    .pincode("411038").monthlyRent(new BigDecimal("8000")).securityDeposit(new BigDecimal("16000"))
                    .bedrooms(1).bathrooms(1).area(160.0).amenities("WiFi,Meals,Laundry")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_greenwoodpg_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_greenwoodpg_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p21 = propertyRepository.findByName("Emerald Heights Apartment").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Emerald Heights Apartment").description("Premium 3BHK apartment with panoramic city skyline views.")
                    .propertyType(PropertyType.APARTMENT).address("Bandra West").city("Mumbai").state("Maharashtra")
                    .pincode("400050").monthlyRent(new BigDecimal("85000")).securityDeposit(new BigDecimal("255000"))
                    .bedrooms(3).bathrooms(3).area(1700.0).amenities("Lift,Gym,Swimming Pool,Parking,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_emeraldheights_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_emeraldheights_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p22 = propertyRepository.findByName("Golden Oak Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Golden Oak Villa").description("Luxurious 5BHK farmhouse-style villa with orchard and lawn.")
                    .propertyType(PropertyType.VILLA).address("Sohna Road").city("Gurugram").state("Haryana")
                    .pincode("122018").monthlyRent(new BigDecimal("95000")).securityDeposit(new BigDecimal("285000"))
                    .bedrooms(5).bathrooms(4).area(4000.0).amenities("Garden,Parking,Orchard,Security,Servant Quarters")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_goldenoakvilla_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_goldenoakvilla_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_goldenoakvilla_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p23 = propertyRepository.findByName("Silver Spring Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Silver Spring Residency").description("Modern 2BHK apartment close to the central business district.")
                    .propertyType(PropertyType.APARTMENT).address("Banjara Hills").city("Hyderabad").state("Telangana")
                    .pincode("500034").monthlyRent(new BigDecimal("36000")).securityDeposit(new BigDecimal("108000"))
                    .bedrooms(2).bathrooms(2).area(1150.0).amenities("Lift,Parking,Gym,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_silverspring_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_silverspring_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p24 = propertyRepository.findByName("Blue Lagoon Studio").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Blue Lagoon Studio").description("Compact studio near the tech park, perfect for singles.")
                    .propertyType(PropertyType.STUDIO).address("Electronic City").city("Bengaluru").state("Karnataka")
                    .pincode("560100").monthlyRent(new BigDecimal("19000")).securityDeposit(new BigDecimal("57000"))
                    .bedrooms(1).bathrooms(1).area(420.0).amenities("Lift,Power Backup,Security")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_bluelagoonstudio_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_bluelagoonstudio_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_bluelagoonstudio_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p25 = propertyRepository.findByName("Crimson Commercial Plaza").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Crimson Commercial Plaza").description("First-floor commercial unit ideal for an office or showroom.")
                    .propertyType(PropertyType.COMMERCIAL).address("FC Road").city("Pune").state("Maharashtra")
                    .pincode("411004").monthlyRent(new BigDecimal("70000")).securityDeposit(new BigDecimal("210000"))
                    .bedrooms(0).bathrooms(2).area(1200.0).amenities("Parking,Power Backup,Lift,Security")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_crimsoncommercial_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_crimsoncommercial_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p26 = propertyRepository.findByName("Ivory Homes 2BHK").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Ivory Homes 2BHK").description("Comfortable 2BHK apartment with a balcony garden view.")
                    .propertyType(PropertyType.APARTMENT).address("Indiranagar").city("Bengaluru").state("Karnataka")
                    .pincode("560038").monthlyRent(new BigDecimal("45000")).securityDeposit(new BigDecimal("135000"))
                    .bedrooms(2).bathrooms(2).area(1050.0).amenities("Lift,Parking,Security,Power Backup")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_ivoryhomes_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_ivoryhomes_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_ivoryhomes_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p27 = propertyRepository.findByName("Jade Mansion Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Jade Mansion Villa").description("Grand 4BHK villa with home theatre and private pool.")
                    .propertyType(PropertyType.VILLA).address("Jubilee Hills").city("Hyderabad").state("Telangana")
                    .pincode("500033").monthlyRent(new BigDecimal("110000")).securityDeposit(new BigDecimal("330000"))
                    .bedrooms(4).bathrooms(4).area(3800.0).amenities("Swimming Pool,Home Theatre,Garden,Parking,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_jademansion_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_jademansion_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p28 = propertyRepository.findByName("Coral Bay Apartments").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Coral Bay Apartments").description("Sea-facing 2BHK apartment with a private balcony.")
                    .propertyType(PropertyType.APARTMENT).address("Marine Drive").city("Mumbai").state("Maharashtra")
                    .pincode("400020").monthlyRent(new BigDecimal("78000")).securityDeposit(new BigDecimal("234000"))
                    .bedrooms(2).bathrooms(2).area(1200.0).amenities("Sea View,Lift,Parking,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coralbayapts_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coralbayapts_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coralbayapts_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p29 = propertyRepository.findByName("Amber Fields Farmhouse").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Amber Fields Farmhouse").description("Sprawling farmhouse getaway with open fields, ideal for weekend living.")
                    .propertyType(PropertyType.HOUSE).address("Lonavala Road").city("Pune").state("Maharashtra")
                    .pincode("410401").monthlyRent(new BigDecimal("30000")).securityDeposit(new BigDecimal("90000"))
                    .bedrooms(3).bathrooms(2).area(2800.0).amenities("Garden,Parking,Open Fields")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_amberfields_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_amberfields_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_amberfields_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p30 = propertyRepository.findByName("Teakwood Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Teakwood Residency").description("Well-connected 3BHK apartment near the airport and business hub.")
                    .propertyType(PropertyType.APARTMENT).address("Aundh").city("Pune").state("Maharashtra")
                    .pincode("411007").monthlyRent(new BigDecimal("32000")).securityDeposit(new BigDecimal("96000"))
                    .bedrooms(3).bathrooms(2).area(1350.0).amenities("Lift,Parking,Power Backup,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_teakwoodresidency_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_teakwoodresidency_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_teakwoodresidency_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p31 = propertyRepository.findByName("Mysore Heritage Home").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Mysore Heritage Home").description("Traditional 3BHK home near the palace grounds.")
                    .propertyType(PropertyType.HOUSE).address("Vontikoppal").city("Mysuru").state("Karnataka")
                    .pincode("570005").monthlyRent(new BigDecimal("22000")).securityDeposit(new BigDecimal("66000"))
                    .bedrooms(3).bathrooms(2).area(1600.0).amenities("Garden,Parking")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_mysoreheritage_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_mysoreheritage_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p32 = propertyRepository.findByName("Candolim Beach Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Candolim Beach Residency").description("2BHK apartment a short walk from Candolim beach.")
                    .propertyType(PropertyType.APARTMENT).address("Fort Aguada Road").city("Panaji").state("Goa")
                    .pincode("403515").monthlyRent(new BigDecimal("42000")).securityDeposit(new BigDecimal("126000"))
                    .bedrooms(2).bathrooms(2).area(1000.0).amenities("Lift,Parking,Sea View,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_candolimresidency_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_candolimresidency_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_candolimresidency_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p33 = propertyRepository.findByName("Indore Central Apartment").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Indore Central Apartment").description("Centrally located 2BHK close to Rajwada and markets.")
                    .propertyType(PropertyType.APARTMENT).address("Palasia").city("Indore").state("Madhya Pradesh")
                    .pincode("452001").monthlyRent(new BigDecimal("17000")).securityDeposit(new BigDecimal("51000"))
                    .bedrooms(2).bathrooms(2).area(950.0).amenities("Lift,Parking,Power Backup")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_indorecentral_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_indorecentral_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p34 = propertyRepository.findByName("Chandigarh Sector 22 Flat").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Chandigarh Sector 22 Flat").description("Well-planned 3BHK in the heart of the city.")
                    .propertyType(PropertyType.APARTMENT).address("Sector 22").city("Chandigarh").state("Chandigarh")
                    .pincode("160022").monthlyRent(new BigDecimal("34000")).securityDeposit(new BigDecimal("102000"))
                    .bedrooms(3).bathrooms(2).area(1400.0).amenities("Lift,Parking,Park,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_chandigarhsector_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_chandigarhsector_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p35 = propertyRepository.findByName("Gomti Riverside Flat").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Gomti Riverside Flat").description("2BHK flat overlooking the Gomti riverfront.")
                    .propertyType(PropertyType.APARTMENT).address("Gomti Nagar").city("Lucknow").state("Uttar Pradesh")
                    .pincode("226010").monthlyRent(new BigDecimal("16000")).securityDeposit(new BigDecimal("48000"))
                    .bedrooms(2).bathrooms(1).area(900.0).amenities("Lift,Parking,River View")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_lucknowgomti_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_lucknowgomti_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p36 = propertyRepository.findByName("Vizag Beach View Apartment").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Vizag Beach View Apartment").description("3BHK apartment with a clear view of the Bay of Bengal.")
                    .propertyType(PropertyType.APARTMENT).address("Beach Road").city("Visakhapatnam").state("Andhra Pradesh")
                    .pincode("530002").monthlyRent(new BigDecimal("38000")).securityDeposit(new BigDecimal("114000"))
                    .bedrooms(3).bathrooms(3).area(1550.0).amenities("Sea View,Lift,Parking,Security")
                    .furnishing("Fully-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_vizagbeachview_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_vizagbeachview_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_vizagbeachview_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p37 = propertyRepository.findByName("Bhopal Lakeside Cottage").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Bhopal Lakeside Cottage").description("Quiet 2BHK cottage near the Upper Lake.")
                    .propertyType(PropertyType.HOUSE).address("Shyamla Hills").city("Bhopal").state("Madhya Pradesh")
                    .pincode("462002").monthlyRent(new BigDecimal("19000")).securityDeposit(new BigDecimal("57000"))
                    .bedrooms(2).bathrooms(1).area(1050.0).amenities("Garden,Parking,Lake View")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_bhopallakeside_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_bhopallakeside_2.jpg").primaryImage(false).sortOrder(1).build());
            return p;
        });

        Property p38 = propertyRepository.findByName("Surat Diamond Park Residency").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Surat Diamond Park Residency").description("Modern 2BHK apartment close to the diamond trading hub.")
                    .propertyType(PropertyType.APARTMENT).address("Ring Road").city("Surat").state("Gujarat")
                    .pincode("395002").monthlyRent(new BigDecimal("21000")).securityDeposit(new BigDecimal("63000"))
                    .bedrooms(2).bathrooms(2).area(1000.0).amenities("Lift,Parking,Power Backup,Security")
                    .furnishing("Semi-Furnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_suratdiamondpark_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_suratdiamondpark_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_suratdiamondpark_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p39 = propertyRepository.findByName("Noida Tech Park Studio").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Noida Tech Park Studio").description("Compact studio close to the Noida IT corridor.")
                    .propertyType(PropertyType.STUDIO).address("Sector 62").city("Noida").state("Uttar Pradesh")
                    .pincode("201309").monthlyRent(new BigDecimal("23000")).securityDeposit(new BigDecimal("69000"))
                    .bedrooms(1).bathrooms(1).area(480.0).amenities("Lift,Power Backup,Security")
                    .furnishing("Fully-Furnished").parking(false).available(true).owner(owner).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_noidatechpark_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_noidatechpark_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_noidatechpark_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });

        Property p40 = propertyRepository.findByName("Coimbatore Greens Villa").orElseGet(() -> {
            Property p = propertyRepository.save(Property.builder()
                    .name("Coimbatore Greens Villa").description("3BHK villa surrounded by greenery on the city outskirts.")
                    .propertyType(PropertyType.VILLA).address("Saravanampatti").city("Coimbatore").state("Tamil Nadu")
                    .pincode("641035").monthlyRent(new BigDecimal("29000")).securityDeposit(new BigDecimal("87000"))
                    .bedrooms(3).bathrooms(3).area(1900.0).amenities("Garden,Parking,Security")
                    .furnishing("Unfurnished").parking(true).available(true).owner(owner).manager(manager).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coimbatoregreens_1.jpg").primaryImage(true).sortOrder(0).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coimbatoregreens_2.jpg").primaryImage(false).sortOrder(1).build());
            propertyImageRepository.save(PropertyImage.builder().property(p).url("/uploads/properties/seed_coimbatoregreens_3.jpg").primaryImage(false).sortOrder(2).build());
            return p;
        });
        if (isFreshDatabase) {
            // Full walkthrough scenario: tenant1 already has an active lease at Skyline Residency
            // with one paid and one unpaid bill, so the demo account has something to explore
            // immediately without needing to run the whole booking workflow first.
            Booking approvedBooking = bookingRepository.save(Booking.builder()
                    .tenant(tenant1).property(skyline).moveInDate(LocalDate.now().minusMonths(2))
                    .notes("Relocating for work, need to move in by month end.")
                    .status(BookingStatus.APPROVED).build());
    
            Lease activeLease = leaseRepository.save(Lease.builder()
                    .tenant(tenant1).property(skyline).booking(approvedBooking)
                    .startDate(LocalDate.now().minusMonths(2)).endDate(LocalDate.now().plusMonths(10))
                    .monthlyRent(skyline.getMonthlyRent()).securityDeposit(skyline.getSecurityDeposit())
                    .terms("Standard 12-month lease. Rent due on the 1st of every month.")
                    .status(LeaseStatus.ACTIVE).build());
    
            skyline.setAvailable(false);
            propertyRepository.save(skyline);
    
            billRepository.save(Bill.builder()
                    .lease(activeLease).tenant(tenant1).property(skyline).billType(BillType.RENT)
                    .amount(skyline.getMonthlyRent()).discount(BigDecimal.ZERO).dueDate(LocalDate.now().minusDays(20))
                    .period(LocalDate.now().minusMonths(1).getMonth() + " " + LocalDate.now().getYear())
                    .status(BillStatus.PAID).build());
    
            billRepository.save(Bill.builder()
                    .lease(activeLease).tenant(tenant1).property(skyline).billType(BillType.RENT)
                    .amount(skyline.getMonthlyRent()).discount(BigDecimal.ZERO).dueDate(LocalDate.now().plusDays(5))
                    .period(LocalDate.now().getMonth() + " " + LocalDate.now().getYear())
                    .status(BillStatus.UNPAID).build());
    
            // A second tenant with a fresh PENDING application, ready to walk through approve -> lease creation.
            bookingRepository.save(Booking.builder()
                    .tenant(tenant2).property(greenPark).moveInDate(LocalDate.now().plusDays(10))
                    .notes("Looking for a family home with a garden.")
                    .status(BookingStatus.PENDING).build());
        }
    }

    private User getOrCreate(String email, String name, String phone, Role role, String rawPassword) {
        return userRepository.findByEmail(email).orElseGet(() -> userRepository.save(User.builder()
                .name(name).email(email).password(passwordEncoder.encode(rawPassword))
                .phone(phone).role(role).enabled(true).build()));
    }
}
