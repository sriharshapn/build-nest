package com.homebuild.backend.config;

import com.homebuild.backend.entity.*;
import com.homebuild.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final LandRepository landRepository;
    private final BlueprintRepository blueprintRepository;
    private final InteriorDesignRepository interiorDesignRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final ProfessionalRepository professionalRepository;
    private final InteriorColourRepository interiorColourRepository;

    public DataInitializer(LandRepository landRepository,
                           BlueprintRepository blueprintRepository,
                           InteriorDesignRepository interiorDesignRepository,
                           SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           ProfessionalRepository professionalRepository,
                           InteriorColourRepository interiorColourRepository) {
        this.landRepository = landRepository;
        this.blueprintRepository = blueprintRepository;
        this.interiorDesignRepository = interiorDesignRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.professionalRepository = professionalRepository;
        this.interiorColourRepository = interiorColourRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (landRepository.count() == 0) {
            seedLands();
        }
        if (blueprintRepository.count() == 0) {
            seedBlueprints();
        }
        if (interiorDesignRepository.count() == 0) {
            seedInteriorDesigns();
        }
        if (interiorColourRepository.count() == 0) {
            seedInteriorColours();
        }
        if (supplierRepository.count() == 0 && productRepository.count() == 0) {
            List<Supplier> suppliers = seedSuppliers();
            seedProducts(suppliers);
        }
        if (professionalRepository.count() == 0) {
            seedProfessionals();
        }
    }

    private void seedLands() {
        List<Land> lands = List.of(
                createLand("East Facing Residential Plot in Whitefield", "Whitefield", "Bengaluru", "Karnataka",
                        "Plot 42, ITPL Main Road, Whitefield, Bengaluru 560066", 12.9698, 77.7500,
                        1200.0, new BigDecimal("7800000"), "RESIDENTIAL", "AVAILABLE",
                        "Raghavendra Rao", "+91-9845011223", "raghav.rao@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("BDA Approved 30x40 Corner Plot in HSR Layout", "HSR Layout", "Bengaluru", "Karnataka",
                        "Sector 2, 27th Main Road, HSR Layout, Bengaluru 560102", 12.9121, 77.6446,
                        1200.0, new BigDecimal("14400000"), "CORNER_PLOT", "AVAILABLE",
                        "Meenakshi Sundaram", "+91-9845022334", "meenakshi.s@example.in",
                        "https://images.unsplash.com/photo-1513584684374-8bab748fbf90"),
                createLand("Premium Villa Plot in Sarjapur Road", "Sarjapur Road", "Bengaluru", "Karnataka",
                        "Near Wipro Corporate Office, Sarjapur Road, Bengaluru 560035", 12.9010, 77.6974,
                        2400.0, new BigDecimal("16800000"), "VILLA_PLOT", "AVAILABLE",
                        "Arjun Shetty", "+91-9900112233", "arjun.shetty@example.in",
                        "https://images.unsplash.com/photo-1564013799919-ab600027ffc6"),
                createLand("Affordable 30x50 Plot in Yelahanka New Town", "Yelahanka", "Bengaluru", "Karnataka",
                        "Phase 4, Yelahanka New Town, Bengaluru 560064", 13.1007, 77.5963,
                        1500.0, new BigDecimal("6750000"), "RESIDENTIAL", "AVAILABLE",
                        "Kiran Gowda", "+91-9880112244", "kiran.gowda@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("Commercial Main Road Plot in Electronic City", "Electronic City", "Bengaluru", "Karnataka",
                        "Phase 1, Hosur Road, Electronic City, Bengaluru 560100", 12.8452, 77.6602,
                        3000.0, new BigDecimal("25500000"), "COMMERCIAL", "AVAILABLE",
                        "Suresh Babu", "+91-9845566778", "suresh.babu@example.in",
                        "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab"),
                createLand("Gated Community Plot in Kanakapura Road", "Kanakapura Road", "Bengaluru", "Karnataka",
                        "Near Art of Living, Kanakapura Road, Bengaluru 560082", 12.8235, 77.5150,
                        1500.0, new BigDecimal("5700000"), "RESIDENTIAL", "AVAILABLE",
                        "Deepak Kulkarni", "+91-9741122334", "deepak.k@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("MUDA Approved Plot in Vijayanagar 4th Stage", "Vijayanagar", "Mysuru", "Karnataka",
                        "4th Stage, 2nd Phase, Vijayanagar, Mysuru 570017", 12.3375, 76.6150,
                        1200.0, new BigDecimal("4200000"), "RESIDENTIAL", "AVAILABLE",
                        "Prashanth Urs", "+91-9845677889", "prashanth.urs@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("Spacious 40x60 Plot in Bogadi", "Bogadi", "Mysuru", "Karnataka",
                        "Ring Road Junction, Bogadi, Mysuru 570026", 12.3012, 76.5975,
                        2400.0, new BigDecimal("7200000"), "VILLA_PLOT", "AVAILABLE",
                        "Nandini Hegde", "+91-9448123456", "nandini.h@example.in",
                        "https://images.unsplash.com/photo-1564013799919-ab600027ffc6"),
                createLand("Coastal Residential Plot in Kadri", "Kadri", "Mangaluru", "Karnataka",
                        "Kadri Hills, Near Mallikatte, Mangaluru 575002", 12.8835, 74.8555,
                        1800.0, new BigDecimal("6300000"), "RESIDENTIAL", "AVAILABLE",
                        "Rohan Alva", "+91-9845990011", "rohan.alva@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("Highway Facing Plot in Surathkal", "Surathkal", "Mangaluru", "Karnataka",
                        "NH-66, Near NITK, Surathkal, Mangaluru 575025", 13.0108, 74.7943,
                        2000.0, new BigDecimal("5400000"), "COMMERCIAL", "AVAILABLE",
                        "Vivek Kamath", "+91-9886123450", "vivek.kamath@example.in",
                        "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab"),
                createLand("OMR Tech Corridor Plot in Sholinganallur", "Sholinganallur", "Chennai", "Tamil Nadu",
                        "Classic Farms Road, Sholinganallur, Chennai 600119", 12.9010, 80.2279,
                        1500.0, new BigDecimal("9750000"), "RESIDENTIAL", "AVAILABLE",
                        "Karthik Subramanian", "+91-9840011223", "karthik.s@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("CMDA Approved Corner Plot in Anna Nagar West", "Anna Nagar", "Chennai", "Tamil Nadu",
                        "2nd Avenue, Anna Nagar West, Chennai 600040", 13.0850, 80.2101,
                        2400.0, new BigDecimal("26400000"), "CORNER_PLOT", "AVAILABLE",
                        "Lakshmi Narayanan", "+91-9840122334", "lakshmi.n@example.in",
                        "https://images.unsplash.com/photo-1513584684374-8bab748fbf90"),
                createLand("DTCP Plot in Tambaram East", "Tambaram", "Chennai", "Tamil Nadu",
                        "Selaiyur Main Road, Tambaram East, Chennai 600059", 12.9249, 80.1372,
                        1200.0, new BigDecimal("4560000"), "RESIDENTIAL", "SOLD",
                        "Murugan V", "+91-9840233445", "murugan.v@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef"),
                createLand("HMDA Approved Villa Plot in Gachibowli", "Gachibowli", "Hyderabad", "Telangana",
                        "Financial District Road, Gachibowli, Hyderabad 500032", 17.4401, 78.3489,
                        2400.0, new BigDecimal("19200000"), "VILLA_PLOT", "AVAILABLE",
                        "Srinivas Reddy", "+91-9849011223", "srinivas.r@example.in",
                        "https://images.unsplash.com/photo-1564013799919-ab600027ffc6"),
                createLand("Residential Plot in Kompally", "Kompally", "Hyderabad", "Telangana",
                        "NH-44, Near Cine Planet, Kompally, Hyderabad 500014", 17.5369, 78.4845,
                        1800.0, new BigDecimal("7560000"), "RESIDENTIAL", "AVAILABLE",
                        "Anitha Rao", "+91-9849122334", "anitha.rao@example.in",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef")
        );
        landRepository.saveAll(lands);
    }

    private Land createLand(String title, String location, String city, String state, String address,
                            Double lat, Double lon, Double area, BigDecimal price, String landType,
                            String status, String sellerName, String sellerPhone, String sellerEmail, String imageUrl) {
        Land l = new Land();
        l.setTitle(title);
        l.setLocation(location);
        l.setCity(city);
        l.setState(state);
        l.setAddress(address);
        l.setLatitude(lat);
        l.setLongitude(lon);
        l.setPlotAreaSqFt(area);
        l.setPrice(price);
        l.setPricePerSqFt(price.divide(BigDecimal.valueOf(area), 2, RoundingMode.HALF_UP));
        l.setLandType(landType);
        l.setDescription("Clear title, ready-for-registration " + landType.toLowerCase() + " plot in " + location + ", " + city + ".");
        l.setAvailabilityStatus(status);
        l.setSellerName(sellerName);
        l.setSellerPhone(sellerPhone);
        l.setSellerEmail(sellerEmail);
        l.setImageUrls(List.of(imageUrl));
        l.setDateListed(LocalDate.now().minusDays(5));
        return l;
    }

    private void seedBlueprints() {
        List<Blueprint> blueprints = List.of(
                createBlueprint("Compact 2BHK East-Facing Plan", "30x40 ft", 30.0, 40.0, 950.0, 1, 2, 2,
                        "MODULAR", true, true, false, "EAST", "MODERN", new BigDecimal("2200000"),
                        "Ground: Living room, modular kitchen, 2 bedrooms, 2 bathrooms, car porch."),
                createBlueprint("Modern 3BHK Duplex 30x40", "30x40 ft", 30.0, 40.0, 1850.0, 2, 3, 3,
                        "OPEN", true, true, true, "EAST", "MODERN", new BigDecimal("4200000"),
                        "Ground: Car parking, living, dining, open kitchen, 1 bedroom. First: 2 bedrooms, family lounge, balcony."),
                createBlueprint("Vastu 3BHK North-Facing 30x40", "30x40 ft", 30.0, 40.0, 1750.0, 2, 3, 3,
                        "CLOSED", true, true, true, "NORTH", "VASTU_COMPLIANT", new BigDecimal("3900000"),
                        "Vastu-compliant layout with NE entrance, SE kitchen, SW master bedroom."),
                createBlueprint("Minimalist 2BHK Starter Home", "20x30 ft", 20.0, 30.0, 1050.0, 2, 2, 2,
                        "OPEN", true, false, true, "NORTH", "MINIMALIST", new BigDecimal("2400000"),
                        "Efficient 600 sq.ft. plot duplex with 2 bedrooms, open kitchen, and terrace balcony."),
                createBlueprint("Contemporary 3BHK 30x50 Plan", "30x50 ft", 30.0, 50.0, 2200.0, 2, 3, 3,
                        "MODULAR", true, true, true, "EAST", "CONTEMPORARY", new BigDecimal("5200000"),
                        "Spacious setback, double-height living, modular kitchen, utility area, 3 bedrooms with attached baths."),
                createBlueprint("Traditional Courtyard 3BHK 40x50", "40x50 ft", 40.0, 50.0, 2400.0, 1, 3, 3,
                        "CLOSED", true, true, true, "EAST", "TRADITIONAL", new BigDecimal("5600000"),
                        "Central open-to-sky courtyard, veranda, pooja room, 3 spacious bedrooms."),
                createBlueprint("Luxury 4BHK Villa 40x60", "40x60 ft", 40.0, 60.0, 3600.0, 2, 4, 4,
                        "OPEN", true, true, true, "NORTH", "CONTEMPORARY", new BigDecimal("8500000"),
                        "2-car garage, home office, double-height foyer, 4 ensuite bedrooms, home theatre."),
                createBlueprint("Modern 4BHK Duplex 40x60", "40x60 ft", 40.0, 60.0, 3400.0, 2, 4, 5,
                        "MODULAR", true, true, true, "EAST", "MODERN", new BigDecimal("7800000"),
                        "4 bedrooms, 5 bathrooms, servant room, landscape garden, rooftop sit-out."),
                createBlueprint("Budget 1BHK Single Floor", "20x30 ft", 20.0, 30.0, 520.0, 1, 1, 1,
                        "SEMI_OPEN", true, false, false, "EAST", "MINIMALIST", new BigDecimal("1250000"),
                        "Compact 1BHK ideal for small plots and tight budgets."),
                createBlueprint("Triplex 4BHK Urban Home 30x40", "30x40 ft", 30.0, 40.0, 2700.0, 3, 4, 4,
                        "MODULAR", true, true, true, "WEST", "MODERN", new BigDecimal("6200000"),
                        "G+2 vertical living: stilt parking, 1st floor living/kitchen/1BR, 2nd floor 3BR + terrace."),
                createBlueprint("South-Facing 3BHK 30x50 Vastu Plan", "30x50 ft", 30.0, 50.0, 2100.0, 2, 3, 3,
                        "CLOSED", true, true, true, "SOUTH", "VASTU_COMPLIANT", new BigDecimal("4900000"),
                        "Designed for south-facing plots with proper ventilation and Vastu zones."),
                createBlueprint("Duplex 3BHK with Home Office 35x45", "35x45 ft", 35.0, 45.0, 2350.0, 2, 3, 3,
                        "OPEN", true, true, true, "NORTH", "CONTEMPORARY", new BigDecimal("5400000"),
                        "Dedicated ground-floor study/home office, spacious living-dining, 3 bedrooms."),
                createBlueprint("Grand 5BHK Estate Villa 50x80", "50x80 ft", 50.0, 80.0, 5200.0, 2, 5, 6,
                        "MODULAR", true, true, true, "EAST", "CONTEMPORARY", new BigDecimal("13500000"),
                        "Luxury estate with lawn, 3-car parking, 5 bedrooms, gym, and entertainment deck."),
                createBlueprint("Eco-Friendly 3BHK 40x60", "40x60 ft", 40.0, 60.0, 2600.0, 1, 3, 3,
                        "OPEN", true, true, true, "EAST", "TRADITIONAL", new BigDecimal("6000000"),
                        "Cross-ventilated single-floor layout with rainwater harvesting pit and solar roof."),
                createBlueprint("G+2 Rental + Owner 30x40", "30x40 ft", 30.0, 40.0, 2800.0, 3, 5, 4,
                        "SEMI_OPEN", true, true, true, "NORTH", "MODERN", new BigDecimal("6500000"),
                        "Ground floor 1BHK rental + parking; 1st & 2nd floor owner's 4BHK duplex.")
        );
        blueprintRepository.saveAll(blueprints);
    }

    private Blueprint createBlueprint(String name, String dims, Double len, Double wid, Double builtUp,
                                      Integer floors, Integer beds, Integer baths, String kitchen,
                                      Boolean living, Boolean parking, Boolean balcony, String orientation,
                                      String style, BigDecimal cost, String layout) {
        Blueprint b = new Blueprint();
        b.setBlueprintName(name);
        b.setPlotDimensions(dims);
        b.setPlotLengthFt(len);
        b.setPlotWidthFt(wid);
        b.setBuiltUpAreaSqFt(builtUp);
        b.setFloors(floors);
        b.setBedrooms(beds);
        b.setBathrooms(baths);
        b.setKitchenType(kitchen);
        b.setHasLivingRoom(living);
        b.setHasParking(parking);
        b.setHasBalcony(balcony);
        b.setPreferredOrientation(orientation);
        b.setArchitecturalStyle(style);
        b.setEstimatedCost(cost);
        b.setRoomLayoutDetails(layout);
        b.setBlueprintImageUrl("https://images.unsplash.com/photo-1503387762-592deb58ef4e");
        b.setBlueprintFileUrl("https://example.com/blueprints/" + name.toLowerCase().replaceAll("[^a-z0-9]+", "-") + ".pdf");
        b.setDescription(style + " style " + beds + "BHK blueprint on " + dims + " plot.");
        return b;
    }

    private void seedInteriorDesigns() {
        List<InteriorDesign> designs = List.of(
                // 4 rooms x 5 Roomwright styles = 20 coordinated interior combinations
                // Living room
                createDesign("Modern Elegance Living", "LIVING_ROOM", "MODERN", "TILES", "WHITE",
                        "Soft greige matte paint", "Simple flat false ceiling with cove lighting",
                        "Three-seater sofa, accent chair, low coffee table",
                        "Warm walnut veneer with slim handles", "Warm recessed spots and one pendant",
                        "Indoor fiddle-leaf fig, linen sheer curtains, minimalist wall frames", "Vitrified tiles, BWR plywood, matte laminate",
                        new BigDecimal("150000"), new BigDecimal("250000"), "₹1.5 Lakh - ₹2.5 Lakh",
                        "Calm neutrals, clean lines and one teal accent. Easy to live with and easy to update.",
                        "#d9d4cc", "#f4f2ee", "#b9a58c", "#8a6a4a", "#2f6f6a"),
                createDesign("Minimal Haven Living", "LIVING_ROOM", "MINIMAL", "WOODEN", "BEIGE",
                        "Chalk-white paint, no pattern", "Plain POP ceiling, no cut-outs",
                        "Three-seater sofa, accent chair, low coffee table",
                        "Handle-less light ash cabinetry", "Concealed strip lights",
                        "Neutral abstract canvas, cotton-linen curtains", "Ash laminate planks, MDF, matte acrylic",
                        new BigDecimal("120000"), new BigDecimal("200000"), "₹1.2 Lakh - ₹2.0 Lakh",
                        "Almost nothing on show. Pale woods, white walls and plenty of open floor.",
                        "#ecebe7", "#fafafa", "#d8d3c8", "#c9b79c", "#1f1f1f"),
                createDesign("Luxury Suite Living", "LIVING_ROOM", "LUXURY", "MARBLE", "WHITE",
                        "Deep green-grey textured finish with fluted panels", "Layered gypsum ceiling with gold-edge profile",
                        "Three-seater sofa, accent chair, low coffee table",
                        "Dark walnut with brass inlay", "Chandelier, wall washers and brass sconces",
                        "Velvet drapes, brass planters, beveled wall mirrors", "Polished marble-look tiles, walnut veneer, brass",
                        new BigDecimal("400000"), new BigDecimal("700000"), "₹4.0 Lakh - ₹7.0 Lakh",
                        "Dark walls, polished stone and brass details for a hotel-suite feel.",
                        "#2c3a3a", "#ebe6da", "#a89f91", "#4a3426", "#c19a4b"),
                createDesign("Boho Retreat Living", "LIVING_ROOM", "BOHO", "TILES", "BROWN",
                        "Sandy plaster with a rust accent wall", "Exposed-look timber beams on plain ceiling",
                        "Three-seater sofa, accent chair, low coffee table",
                        "Cane-front cabinets in natural teak", "Rattan pendants and string lights",
                        "Woven jute rug, terracotta vases, macrame wall art", "Terracotta-toned tiles, natural teak, cane",
                        new BigDecimal("180000"), new BigDecimal("300000"), "₹1.8 Lakh - ₹3.0 Lakh",
                        "Layered textures, cane and rattan, earthy clay and rust tones.",
                        "#e3cdb4", "#f3ece1", "#c6a27a", "#9a6b43", "#b4533c"),
                createDesign("Classic Heritage Living", "LIVING_ROOM", "CLASSIC", "WOODEN", "BROWN",
                        "Pale sage paint with wainscot panelling", "Ornate cornice with ceiling rose",
                        "Three-seater sofa, accent chair, low coffee table",
                        "Raised-panel cabinetry in stained mahogany", "Crystal-style pendant and table lamps",
                        "Handloom silk curtains, brass accents, classic frames", "Herringbone wood-look flooring, mahogany",
                        new BigDecimal("250000"), new BigDecimal("450000"), "₹2.5 Lakh - ₹4.5 Lakh",
                        "Panelled walls, cornices and herringbone floors with a wine-red accent.",
                        "#cfd8d6", "#f6f4ef", "#8f8576", "#5c4332", "#8a2f3a"),

                // Bedroom
                createDesign("Modern Elegance Bedroom", "BEDROOM", "MODERN", "TILES", "BEIGE",
                        "Soft greige matte paint", "Simple flat false ceiling with cove lighting",
                        "Queen bed with upholstered headboard, bedside tables",
                        "Warm walnut veneer with slim handles", "Warm recessed spots and one pendant",
                        "Textured throw pillows, blackout linen drapes", "Large-format light oak-look tiles, BWR ply",
                        new BigDecimal("160000"), new BigDecimal("280000"), "₹1.6 Lakh - ₹2.8 Lakh",
                        "Calm neutrals, clean lines and one teal accent. Easy to live with and easy to update.",
                        "#d9d4cc", "#f4f2ee", "#b9a58c", "#8a6a4a", "#2f6f6a"),
                createDesign("Minimal Haven Bedroom", "BEDROOM", "MINIMAL", "WOODEN", "BEIGE",
                        "Chalk-white paint, no pattern", "Plain POP ceiling, no cut-outs",
                        "Queen bed with upholstered headboard, bedside tables",
                        "Handle-less light ash cabinetry", "Concealed strip lights",
                        "Bamboo blinds, indoor snake plant", "Pale ash laminate planks, birch plywood",
                        new BigDecimal("110000"), new BigDecimal("190000"), "₹1.1 Lakh - ₹1.9 Lakh",
                        "Almost nothing on show. Pale woods, white walls and plenty of open floor.",
                        "#ecebe7", "#fafafa", "#d8d3c8", "#c9b79c", "#1f1f1f"),
                createDesign("Luxury Suite Bedroom", "BEDROOM", "LUXURY", "MARBLE", "CREAM",
                        "Deep green-grey textured finish with fluted panels", "Layered gypsum ceiling with gold-edge profile",
                        "Queen bed with upholstered headboard, bedside tables",
                        "Dark walnut with brass inlay", "Chandelier, wall washers and brass sconces",
                        "Layered sheer & velvet drapes, plush rug", "Polished marble-look tiles, fluted veneer",
                        new BigDecimal("350000"), new BigDecimal("600000"), "₹3.5 Lakh - ₹6.0 Lakh",
                        "Dark walls, polished stone and brass details for a hotel-suite feel.",
                        "#2c3a3a", "#ebe6da", "#a89f91", "#4a3426", "#c19a4b"),
                createDesign("Boho Retreat Bedroom", "BEDROOM", "BOHO", "TILES", "BROWN",
                        "Sandy plaster with a rust accent wall", "Exposed-look timber beams on plain ceiling",
                        "Queen bed with upholstered headboard, bedside tables",
                        "Cane-front cabinets in natural teak", "Rattan pendants and string lights",
                        "Woven dhurrie, terracotta planters", "Terracotta-toned tiles, teak, cane",
                        new BigDecimal("140000"), new BigDecimal("240000"), "₹1.4 Lakh - ₹2.4 Lakh",
                        "Layered textures, cane and rattan, earthy clay and rust tones.",
                        "#e3cdb4", "#f3ece1", "#c6a27a", "#9a6b43", "#b4533c"),
                createDesign("Classic Heritage Bedroom", "BEDROOM", "CLASSIC", "WOODEN", "BROWN",
                        "Pale sage paint with wainscot panelling", "Ornate cornice with ceiling rose",
                        "Queen bed with upholstered headboard, bedside tables",
                        "Raised-panel cabinetry in stained mahogany", "Crystal-style pendant and table lamps",
                        "Block-print cotton curtains, framed botanicals", "Herringbone wood-look flooring, mahogany",
                        new BigDecimal("200000"), new BigDecimal("350000"), "₹2.0 Lakh - ₹3.5 Lakh",
                        "Panelled walls, cornices and herringbone floors with a wine-red accent.",
                        "#cfd8d6", "#f6f4ef", "#8f8576", "#5c4332", "#8a2f3a"),

                // Kitchen
                createDesign("Modern Elegance Kitchen", "KITCHEN", "MODERN", "TILES", "GREY",
                        "Soft greige matte paint", "Simple flat false ceiling with cove lighting",
                        "Modular base and wall units, island or breakfast counter",
                        "Warm walnut veneer with slim handles", "Warm recessed spots and one pendant",
                        "Herb planter pots, sleek chimney & built-in hob", "Anti-skid vitrified tiles, BWP marine ply",
                        new BigDecimal("200000"), new BigDecimal("350000"), "₹2.0 Lakh - ₹3.5 Lakh",
                        "Calm neutrals, clean lines and one teal accent. Easy to live with and easy to update.",
                        "#d9d4cc", "#f4f2ee", "#b9a58c", "#8a6a4a", "#2f6f6a"),
                createDesign("Minimal Haven Kitchen", "KITCHEN", "MINIMAL", "TILES", "WHITE",
                        "Chalk-white paint, no pattern", "Plain POP ceiling, no cut-outs",
                        "Modular base and wall units, island or breakfast counter",
                        "Handle-less light ash cabinetry", "Concealed strip lights",
                        "Magnetic spice rack, clean backsplash tiles", "Matte white tiles, HDHMR, nano-white top",
                        new BigDecimal("160000"), new BigDecimal("260000"), "₹1.6 Lakh - ₹2.6 Lakh",
                        "Almost nothing on show. Pale woods, white walls and plenty of open floor.",
                        "#ecebe7", "#fafafa", "#d8d3c8", "#c9b79c", "#1f1f1f"),
                createDesign("Luxury Suite Kitchen", "KITCHEN", "LUXURY", "MARBLE", "WHITE",
                        "Deep green-grey textured finish with fluted panels", "Layered gypsum ceiling with gold-edge profile",
                        "Modular base and wall units, island or breakfast counter",
                        "Dark walnut with brass inlay", "Chandelier, wall washers and brass sconces",
                        "Wine rack, brass faucet fixtures", "Polished marble-look tiles, quartz island",
                        new BigDecimal("450000"), new BigDecimal("800000"), "₹4.5 Lakh - ₹8.0 Lakh",
                        "Dark walls, polished stone and brass details for a hotel-suite feel.",
                        "#2c3a3a", "#ebe6da", "#a89f91", "#4a3426", "#c19a4b"),
                createDesign("Boho Retreat Kitchen", "KITCHEN", "BOHO", "TILES", "BROWN",
                        "Sandy plaster with a rust accent wall", "Exposed-look timber beams on plain ceiling",
                        "Modular base and wall units, island or breakfast counter",
                        "Cane-front cabinets in natural teak", "Rattan pendants and string lights",
                        "Open wooden shelves, ceramic jars", "Terracotta-toned tiles, teak cabinetry",
                        new BigDecimal("180000"), new BigDecimal("300000"), "₹1.8 Lakh - ₹3.0 Lakh",
                        "Layered textures, cane and rattan, earthy clay and rust tones.",
                        "#e3cdb4", "#f3ece1", "#c6a27a", "#9a6b43", "#b4533c"),
                createDesign("Classic Heritage Kitchen", "KITCHEN", "CLASSIC", "GRANITE", "GREY",
                        "Pale sage paint with wainscot panelling", "Ornate cornice with ceiling rose",
                        "Modular base and wall units, island or breakfast counter",
                        "Raised-panel cabinetry in stained mahogany", "Crystal-style pendant and table lamps",
                        "Subway tile backsplash, brass pulls", "Granite flooring, stained mahogany",
                        new BigDecimal("220000"), new BigDecimal("380000"), "₹2.2 Lakh - ₹3.8 Lakh",
                        "Panelled walls, cornices and herringbone floors with a wine-red accent.",
                        "#cfd8d6", "#f6f4ef", "#8f8576", "#5c4332", "#8a2f3a"),

                // Bathroom
                createDesign("Modern Elegance Bathroom", "BATHROOM", "MODERN", "TILES", "GREY",
                        "Soft greige matte paint", "Simple flat false ceiling with cove lighting",
                        "Wall-hung vanity, framed mirror, walk-in shower",
                        "Warm walnut veneer with slim handles", "Warm recessed spots and one pendant",
                        "Frameless glass shower partition, indoor fern", "Anti-skid matte tiles, HDHMR vanity",
                        new BigDecimal("90000"), new BigDecimal("160000"), "₹90,000 - ₹1.6 Lakh",
                        "Calm neutrals, clean lines and one teal accent. Easy to live with and easy to update.",
                        "#d9d4cc", "#f4f2ee", "#b9a58c", "#8a6a4a", "#2f6f6a"),
                createDesign("Minimal Haven Bathroom", "BATHROOM", "MINIMAL", "TILES", "WHITE",
                        "Chalk-white paint, no pattern", "Plain POP ceiling, no cut-outs",
                        "Wall-hung vanity, framed mirror, walk-in shower",
                        "Handle-less light ash cabinetry", "Concealed strip lights",
                        "Minimalist chrome towel rail", "Ceramic anti-skid tiles, PVC vanity",
                        new BigDecimal("60000"), new BigDecimal("110000"), "₹60,000 - ₹1.1 Lakh",
                        "Almost nothing on show. Pale woods, white walls and plenty of open floor.",
                        "#ecebe7", "#fafafa", "#d8d3c8", "#c9b79c", "#1f1f1f"),
                createDesign("Luxury Suite Bathroom", "BATHROOM", "LUXURY", "MARBLE", "WHITE",
                        "Deep green-grey textured finish with fluted panels", "Layered gypsum ceiling with gold-edge profile",
                        "Wall-hung vanity, framed mirror, walk-in shower",
                        "Dark walnut with brass inlay", "Chandelier, wall washers and brass sconces",
                        "Freestanding bathtub, gold rain shower", "Polished marble-look tiles, brass fixtures",
                        new BigDecimal("250000"), new BigDecimal("450000"), "₹2.5 Lakh - ₹4.5 Lakh",
                        "Dark walls, polished stone and brass details for a hotel-suite feel.",
                        "#2c3a3a", "#ebe6da", "#a89f91", "#4a3426", "#c19a4b"),
                createDesign("Boho Retreat Bathroom", "BATHROOM", "BOHO", "TILES", "BROWN",
                        "Sandy plaster with a rust accent wall", "Exposed-look timber beams on plain ceiling",
                        "Wall-hung vanity, framed mirror, walk-in shower",
                        "Cane-front cabinets in natural teak", "Rattan pendants and string lights",
                        "Woven laundry basket, terracotta planter", "Terracotta-toned tiles, teak vanity",
                        new BigDecimal("85000"), new BigDecimal("150000"), "₹85,000 - ₹1.5 Lakh",
                        "Layered textures, cane and rattan, earthy clay and rust tones.",
                        "#e3cdb4", "#f3ece1", "#c6a27a", "#9a6b43", "#b4533c"),
                createDesign("Classic Heritage Bathroom", "BATHROOM", "CLASSIC", "MARBLE", "BEIGE",
                        "Pale sage paint with wainscot panelling", "Ornate cornice with ceiling rose",
                        "Wall-hung vanity, framed mirror, walk-in shower",
                        "Raised-panel cabinetry in stained mahogany", "Crystal-style pendant and table lamps",
                        "Beveled mirror, antique brass taps", "Stone-look tiles, mahogany vanity",
                        new BigDecimal("130000"), new BigDecimal("220000"), "₹1.3 Lakh - ₹2.2 Lakh",
                        "Panelled walls, cornices and herringbone floors with a wine-red accent.",
                        "#cfd8d6", "#f6f4ef", "#8f8576", "#5c4332", "#8a2f3a")
        );
        interiorDesignRepository.saveAll(designs);
    }

    private InteriorDesign createDesign(String name, String roomType, String style, String floorType, String floorColour,
                                        String wallPaint, String ceiling, String furniture, String woodwork, String lighting,
                                        String decor, String materials, BigDecimal minB, BigDecimal maxB, String label,
                                        String desc, String cWall, String cCeiling, String cFloor, String cWood, String cAccent) {
        InteriorDesign d = new InteriorDesign();
        d.setDesignName(name);
        d.setRoomType(roomType);
        d.setInteriorStyle(style);
        d.setFlooringType(floorType);
        d.setFlooringColour(floorColour);
        d.setWallPaintColours(wallPaint);
        d.setCeilingDetails(ceiling);
        d.setFurnitureRecommendations(furniture);
        d.setWoodworkDesign(woodwork);
        d.setLightingSuggestions(lighting);
        d.setDecorSuggestions(decor);
        d.setRecommendedMaterials(materials);
        d.setMinBudget(minB);
        d.setMaxBudget(maxB);
        d.setBudgetRangeLabel(label);
        d.setDescription(desc);
        d.setWallColorHex(cWall);
        d.setCeilingColorHex(cCeiling);
        d.setFloorColorHex(cFloor);
        d.setWoodColorHex(cWood);
        d.setAccentColorHex(cAccent);
        d.setDesignImageUrls(List.of("https://images.unsplash.com/photo-1618221195710-dd6b41faaea6"));
        return d;
    }

    private List<Supplier> seedSuppliers() {
        List<Supplier> suppliers = List.of(
                createSupplier("Sri Lakshmi Granites & Tiles", "Bengaluru", "Bommanahalli", "Hosur Road, Bommanahalli, Bengaluru 560068", "+91-9845111001", "sales@lakshmitiles.in", "29AABCS1234A1Z5"),
                createSupplier("Namma Bengaluru Hardware & Timber", "Bengaluru", "Whitefield", "ITPL Main Road, Whitefield, Bengaluru 560066", "+91-9845111002", "info@nammahardware.in", "29AABCN2345B1Z6"),
                createSupplier("Cauvery Paints & Sanitaryware", "Bengaluru", "Rajajinagar", "Dr Rajkumar Road, Rajajinagar, Bengaluru 560010", "+91-9845111003", "orders@cauverypaints.in", "29AABCC3456C1Z7"),
                createSupplier("Deccan Steel & Cement Depot", "Bengaluru", "Peenya", "Peenya Industrial Area, Bengaluru 560058", "+91-9845111004", "dispatch@deccansteel.in", "29AABCD4567D1Z8"),
                createSupplier("Mysuru Heritage Wood & Ply", "Mysuru", "Hebbal", "Hebbal Industrial Estate, Mysuru 570016", "+91-9845111005", "contact@mysuruwood.in", "29AABCM5678E1Z9"),
                createSupplier("Karavali Building Mart", "Mangaluru", "Kankanady", "Kankanady Bypass, Mangaluru 575002", "+91-9845111006", "sales@karavalimart.in", "29AABCK6789F1Z0"),
                createSupplier("Coromandel Lights & Electricals", "Chennai", "T. Nagar", "Usman Road, T. Nagar, Chennai 600017", "+91-9840111007", "support@coromandellights.in", "33AABCC7890G1Z1"),
                createSupplier("Madras Interiors & Furnishings", "Chennai", "Velachery", "100 Feet Bypass Road, Velachery, Chennai 600042", "+91-9840111008", "hello@madrasinteriors.in", "33AABCM8901H1Z2"),
                createSupplier("Deccan Marble & Bath Studio", "Hyderabad", "Madhapur", "Hitech City Main Road, Madhapur, Hyderabad 500081", "+91-9849111009", "studio@deccanmarble.in", "36AABCD9012I1Z3"),
                createSupplier("Telangana Infra Materials", "Hyderabad", "Uppal", "Nacharam-Uppal Road, Hyderabad 500039", "+91-9849111010", "sales@telanganainfra.in", "36AABCT0123J1Z4")
        );
        return supplierRepository.saveAll(suppliers);
    }

    private Supplier createSupplier(String name, String city, String location, String address,
                                    String phone, String email, String gst) {
        Supplier s = new Supplier();
        s.setStoreName(name);
        s.setCity(city);
        s.setLocation(location);
        s.setAddress(address);
        s.setContactNumber(phone);
        s.setEmail(email);
        s.setGstNumber(gst);
        return s;
    }

    private void seedProducts(List<Supplier> s) {
        Supplier blrTiles = s.get(0);
        Supplier blrWood = s.get(1);
        Supplier blrPaint = s.get(2);
        Supplier blrSteel = s.get(3);
        Supplier mysWood = s.get(4);
        Supplier mglMart = s.get(5);
        Supplier chnElec = s.get(6);
        Supplier chnFurn = s.get(7);
        Supplier hydBath = s.get(8);
        Supplier hydInfra = s.get(9);

        List<Product> products = List.of(
                createProduct("Kajaria Eternity Glossy White Vitrified Tile", "TILES", "Kajaria", new BigDecimal("85"), "sq.ft", 1500, "White", "Vitrified Ceramic", "600x1200 mm double-charge vitrified tile", blrTiles),
                createProduct("Somany Matte Grey Anti-Skid Floor Tile", "TILES", "Somany", new BigDecimal("68"), "sq.ft", 900, "Grey", "Ceramic", "300x300 mm bathroom & balcony anti-skid tile", blrTiles),
                createProduct("Nitco Italian Statuario Porcelain Slab", "TILES", "Nitco", new BigDecimal("210"), "sq.ft", 450, "White", "Porcelain", "800x1600 mm marble-finish slab", hydBath),
                createProduct("Asian Paints Royale Luxury Emulsion", "PAINTS", "Asian Paints", new BigDecimal("680"), "litre", 250, "Ivory", "Acrylic Emulsion", "Washable interior emulsion with Teflon protection", blrPaint),
                createProduct("Berger Silk Glamour Interior Paint", "PAINTS", "Berger", new BigDecimal("590"), "litre", 180, "Sage Green", "Acrylic Emulsion", "Soft sheen luxury interior wall paint", blrPaint),
                createProduct("Dulux Weathershield Exterior Paint", "PAINTS", "Dulux", new BigDecimal("520"), "litre", 300, "Off-White", "Weatherproof Emulsion", "UV & monsoon resistant exterior paint", mglMart),
                createProduct("UltraTech OPC 53 Grade Cement", "CEMENT", "UltraTech", new BigDecimal("410"), "bag", 800, "Grey", "Portland Cement", "50 kg bag for structural RCC work", blrSteel),
                createProduct("ACC Suraksha Power Cement", "CEMENT", "ACC", new BigDecimal("395"), "bag", 600, "Grey", "PPC Cement", "50 kg bag ideal for masonry and plastering", hydInfra),
                createProduct("JSW Neosteel 550D TMT Bar 12mm", "STEEL", "JSW Steel", new BigDecimal("68"), "kg", 5000, "Metallic", "TMT Steel", "Fe 550D earthquake-resistant reinforcement steel", blrSteel),
                createProduct("Tata Tiscon 550SD TMT Bar 16mm", "STEEL", "Tata Steel", new BigDecimal("71"), "kg", 4000, "Metallic", "TMT Steel", "High ductility structural steel bar", hydInfra),
                createProduct("Burma Teak Seasoned Timber", "WOOD", "GreenTimber", new BigDecimal("4200"), "cu.ft", 120, "Golden Brown", "Teak Wood", "Kiln-seasoned Grade-A teak for main doors & frames", mysWood),
                createProduct("Honne Hardwood Frame Timber", "WOOD", "Mysuru Woods", new BigDecimal("2100"), "cu.ft", 200, "Brown", "Honne Wood", "Termite-resistant Indian kino wood", mysWood),
                createProduct("CenturyPly Architect Ply BWP 19mm", "PLYWOOD", "CenturyPly", new BigDecimal("145"), "sq.ft", 650, "Natural", "BWP Marine Plywood", "IS:710 boiling waterproof plywood for kitchens", blrWood),
                createProduct("Greenply Ecotec MR Plywood 18mm", "PLYWOOD", "Greenply", new BigDecimal("98"), "sq.ft", 800, "Natural", "MR Plywood", "Moisture-resistant plywood for wardrobes", blrWood),
                createProduct("Urban Ladder L-Shaped Fabric Sofa", "FURNITURE", "Urban Ladder", new BigDecimal("48500"), "piece", 12, "Grey", "Solid Wood & Fabric", "5-seater L-shaped sectional sofa", chnFurn),
                createProduct("Wakefit Sheesham King Storage Bed", "FURNITURE", "Wakefit", new BigDecimal("34999"), "piece", 18, "Walnut", "Sheesham Wood", "King size box-storage bed", chnFurn),
                createProduct("Teakwood 6-Seater Dining Table Set", "FURNITURE", "HomeTown", new BigDecimal("42000"), "set", 8, "Brown", "Teak & Marble", "6-seater dining table with cushioned chairs", chnFurn),
                createProduct("Philips Hue Recessed LED Downlight 15W", "LIGHTING", "Philips", new BigDecimal("750"), "piece", 350, "Warm White", "Aluminum & Polycarbonate", "3000K warm white slim LED panel", chnElec),
                createProduct("Havells Crystal Dining Chandelier", "LIGHTING", "Havells", new BigDecimal("12500"), "piece", 14, "Gold", "Crystal & Brass", "6-lamp modern warm chandelier", chnElec),
                createProduct("Wipro Garnet LED Strip Light 5m", "LIGHTING", "Wipro", new BigDecimal("890"), "roll", 120, "Warm White", "LED Strip", "24V cove lighting strip", chnElec),
                createProduct("Jaquar Rimless Wall Hung WC", "SANITARYWARE", "Jaquar", new BigDecimal("14800"), "piece", 35, "White", "Vitreous China", "Soft-close seat cover with concealed cistern support", blrPaint),
                createProduct("Kohler Modern Vessel Wash Basin", "SANITARYWARE", "Kohler", new BigDecimal("8900"), "piece", 40, "White", "Ceramic", "Countertop rectangular ceramic basin", hydBath),
                createProduct("Hindware Overhead Rain Shower 8-inch", "SANITARYWARE", "Hindware", new BigDecimal("3400"), "piece", 60, "Chrome", "Stainless Steel", "Ultra-thin square rain shower head", hydBath),
                createProduct("Finolex FR PVC Insulated Wire 2.5 sq.mm", "ELECTRICAL", "Finolex", new BigDecimal("2450"), "coil", 150, "Red", "Copper & PVC", "90m flame-retardant house wiring coil", chnElec),
                createProduct("Schneider Livia Modular Switch 6A", "ELECTRICAL", "Schneider", new BigDecimal("115"), "piece", 1200, "White", "Polycarbonate", "1-way modular switch", chnElec),
                createProduct("Godrej Teak Veneer Flush Main Door", "DOORS", "Godrej", new BigDecimal("18500"), "piece", 25, "Teak Brown", "Teak Veneer & Core", "8x3.5 ft laminated main entrance door", blrWood),
                createProduct("UPVC Sliding Window 5x4 ft", "WINDOWS", "Fenesta", new BigDecimal("16200"), "piece", 30, "White", "UPVC & Toughened Glass", "2-track soundproof UPVC sliding window with mesh", mglMart),
                createProduct("Aluminium Casement Window 4x4 ft", "WINDOWS", "Jindal", new BigDecimal("9800"), "piece", 40, "Charcoal Black", "Powder-coated Aluminium", "Thermal-break casement window", mglMart),
                createProduct("WPC Fluted Wall Panel 8x1 ft", "DECORATIVE", "EuroPratik", new BigDecimal("1150"), "panel", 220, "Walnut", "WPC", "Termite-proof decorative TV backdrop panel", blrWood),
                createProduct("3D Acoustic Wooden Wall Slat Panel", "DECORATIVE", "DecoCraft", new BigDecimal("2800"), "panel", 95, "Oak", "MDF & Felt", "Sound-absorbing decorative wall panel", chnFurn)
        );
        productRepository.saveAll(products);
    }

    private Product createProduct(String name, String category, String brand, BigDecimal price,
                                  String unit, int stock, String colour, String material,
                                  String specs, Supplier supplier) {
        Product p = new Product();
        p.setProductName(name);
        p.setCategory(category);
        p.setBrand(brand);
        p.setDescription(brand + " " + name + " — " + specs);
        p.setPrice(price);
        p.setUnit(unit);
        p.setStockQuantity(stock);
        p.setAvailabilityStatus(stock <= 0 ? "OUT_OF_STOCK" : (stock <= 15 ? "LOW_STOCK" : "IN_STOCK"));
        p.setColour(colour);
        p.setMaterial(material);
        p.setSpecifications(specs);
        p.setSupplier(supplier);
        p.setProductImageUrls(List.of("https://images.unsplash.com/photo-1581092160607-ee22621dd758"));
        return p;
    }

    private void seedProfessionals() {
        List<Professional> professionals = List.of(
                createProf("Er. Rajeshwar Kulkarni", "CIVIL_ENGINEER", "Structural Design & RCC Residential Homes", 12,
                        "B.E. Civil, M.Tech Structural", "AutoCAD, STAAD.Pro, RCC Detailing, Site Supervision",
                        "+91-9845200101", "rajeshwar.k@example.in", "Bengaluru", "Indiranagar", "Indiranagar, Whitefield, HSR Layout",
                        "AVAILABLE", new BigDecimal("1200"), new BigDecimal("4500"), new BigDecimal("180000"), 4.8,
                        "Whitefield Duplex Villa", "Bengaluru", 2024, new BigDecimal("7500000")),
                createProf("Er. Ananya Deshmukh", "CIVIL_ENGINEER", "Eco-Friendly & Rainwater Harvesting Homes", 7,
                        "B.E. Civil Engineering", "Estimation, BOQ, Green Building, Quality Control",
                        "+91-9845200102", "ananya.d@example.in", "Bengaluru", "Jayanagar", "Jayanagar, JP Nagar, Banashankari",
                        "AVAILABLE", new BigDecimal("950"), new BigDecimal("3800"), new BigDecimal("140000"), 4.7,
                        "JP Nagar 3BHK Residence", "Bengaluru", 2025, new BigDecimal("5200000")),
                createProf("Ar. Vikramaditya Menon", "ARCHITECT", "Modern & Contemporary Villa Architecture", 14,
                        "B.Arch, M.Arch (COA Registered)", "3D BIM, Revit, Vastu Planning, Facade Design",
                        "+91-9845200103", "vikram.menon@example.in", "Bengaluru", "Koramangala", "All Bengaluru & Mysuru",
                        "AVAILABLE", new BigDecimal("1500"), new BigDecimal("6000"), new BigDecimal("250000"), 4.9,
                        "Koramangala Courtyard Villa", "Bengaluru", 2024, new BigDecimal("12000000")),
                createProf("Ar. Sneha Murthy", "ARCHITECT", "Compact Urban Plots & Vastu Homes", 6,
                        "B.Arch (COA Registered)", "SketchUp, V-Ray, 30x40 Plot Optimization",
                        "+91-9845200104", "sneha.murthy@example.in", "Mysuru", "Vijayanagar", "Mysuru, Mandya, Bengaluru South",
                        "AVAILABLE", new BigDecimal("1000"), new BigDecimal("4000"), new BigDecimal("120000"), 4.6,
                        "Vijayanagar 30x40 Duplex", "Mysuru", 2025, new BigDecimal("4400000")),
                createProf("Mahesh Gowda Builders", "CONTRACTOR", "Turnkey Residential Home Construction", 18,
                        "Diploma in Civil Engineering", "Turnkey Execution, Material Procurement, Labour Management",
                        "+91-9845200105", "mahesh.builders@example.in", "Bengaluru", "Yelahanka", "Yelahanka, Hebbal, Jakkur",
                        "AVAILABLE", null, new BigDecimal("5000"), new BigDecimal("1850"), 4.7,
                        "Yelahanka G+2 Independent House", "Bengaluru", 2024, new BigDecimal("6800000")),
                createProf("Srinivas & Sons Constructions", "CONTRACTOR", "Duplex & Commercial Building Execution", 15,
                        "Licensed Class-1 Contractor", "Foundation, Masonry, Plastering, Waterproofing",
                        "+91-9849200106", "srinivas.const@example.in", "Hyderabad", "Gachibowli", "Gachibowli, Madhapur, Kondapur",
                        "BUSY", null, new BigDecimal("4800"), new BigDecimal("1900"), 4.6,
                        "Madhapur 4BHK Villa", "Hyderabad", 2023, new BigDecimal("9500000")),
                createProf("Priya Nair", "INTERIOR_DESIGNER", "Modern & Scandinavian Home Interiors", 8,
                        "B.Des Interior Design", "Modular Kitchens, Wardrobes, Lighting, Space Planning",
                        "+91-9845200107", "priya.nair@example.in", "Bengaluru", "HSR Layout", "HSR Layout, Bellandur, Sarjapur",
                        "AVAILABLE", new BigDecimal("1100"), new BigDecimal("4500"), new BigDecimal("160000"), 4.9,
                        "HSR 3BHK Scandinavian Interior", "Bengaluru", 2025, new BigDecimal("1400000")),
                createProf("Karthik Subramanian", "INTERIOR_DESIGNER", "Luxury & Traditional South Indian Interiors", 11,
                        "M.Des Interior Architecture", "Teak Woodwork, False Ceiling, Luxury Living Rooms",
                        "+91-9840200108", "karthik.interiors@example.in", "Chennai", "Anna Nagar", "Anna Nagar, Adyar, Velachery",
                        "AVAILABLE", new BigDecimal("1300"), new BigDecimal("5200"), new BigDecimal("210000"), 4.8,
                        "Adyar Luxury Penthouse", "Chennai", 2024, new BigDecimal("2800000")),
                createProf("Ramesh Kumar", "ELECTRICIAN", "Residential Concealed Wiring & Smart Home Setup", 10,
                        "ITI Electrician (Licensed)", "3-Phase Wiring, DB Dressing, Inverter & Solar Wiring",
                        "+91-9845200109", "ramesh.elec@example.in", "Bengaluru", "Whitefield", "Whitefield, KR Puram, Marathahalli",
                        "AVAILABLE", new BigDecimal("350"), new BigDecimal("1400"), new BigDecimal("45000"), 4.7,
                        "Whitefield Smart Home Wiring", "Bengaluru", 2025, new BigDecimal("220000")),
                createProf("Senthil Nathan", "ELECTRICIAN", "Commercial & Home Electrical Maintenance", 8,
                        "ITI Electrical", "Earthing, Surge Protection, LED Lighting",
                        "+91-9840200110", "senthil.e@example.in", "Chennai", "Tambaram", "Tambaram, Chromepet, Sholinganallur",
                        "AVAILABLE", new BigDecimal("300"), new BigDecimal("1200"), new BigDecimal("38000"), 4.5,
                        "Sholinganallur 3BHK Wiring", "Chennai", 2024, new BigDecimal("150000")),
                createProf("Venkatesh P", "PLUMBER", "CPVC/UPVC Concealed Plumbing & Rainwater Harvesting", 12,
                        "Certified Plumbing Technician", "Bathroom Fittings, Pressure Pumps, Solar Water Heater",
                        "+91-9845200111", "venkatesh.plumb@example.in", "Bengaluru", "BTM Layout", "BTM Layout, Koramangala, HSR",
                        "AVAILABLE", new BigDecimal("350"), new BigDecimal("1350"), new BigDecimal("42000"), 4.6,
                        "BTM Duplex Plumbing", "Bengaluru", 2024, new BigDecimal("180000")),
                createProf("Imran Shaik", "PLUMBER", "Luxury Sanitaryware & Jacuzzi Installation", 9,
                        "ITI Plumbing", "Concealed Cisterns, Diverters, Drainage Layout",
                        "+91-9849200112", "imran.plumb@example.in", "Hyderabad", "Madhapur", "Madhapur, Jubilee Hills, Gachibowli",
                        "AVAILABLE", new BigDecimal("400"), new BigDecimal("1500"), new BigDecimal("50000"), 4.8,
                        "Jubilee Hills Villa Plumbing", "Hyderabad", 2025, new BigDecimal("320000")),
                createProf("Vishwanath Acharya", "CARPENTER", "Custom Teak Doors & Modular Woodwork", 16,
                        "Master Carpenter", "Main Doors, Wardrobes, Modular Kitchens, Wood Polishing",
                        "+91-9845200113", "vishwa.carp@example.in", "Mangaluru", "Kadri", "Mangaluru, Udupi",
                        "AVAILABLE", new BigDecimal("400"), new BigDecimal("1600"), new BigDecimal("85000"), 4.9,
                        "Kadri Heritage Teak Doors", "Mangaluru", 2024, new BigDecimal("450000")),
                createProf("Manjunath S", "CARPENTER", "Modern Plywood Wardrobes & TV Units", 9,
                        "Trained Furniture Craftsman", "Laminate Finishing, Soft-Close Hinges, False Ceiling Framing",
                        "+91-9845200114", "manju.wood@example.in", "Bengaluru", "Rajajinagar", "Rajajinagar, Malleswaram, Vijayanagar",
                        "AVAILABLE", new BigDecimal("350"), new BigDecimal("1400"), new BigDecimal("65000"), 4.6,
                        "Malleswaram Modular Kitchen", "Bengaluru", 2025, new BigDecimal("280000")),
                createProf("Nagaraj K", "PAINTER", "Interior Emulsion, Texture & Exterior Waterproofing", 11,
                        "Asian Paints Certified Applicator", "Wall Putty, Royale Finish, Texture Walls, Wood Polish",
                        "+91-9845200115", "nagaraj.paint@example.in", "Bengaluru", "Electronic City", "Electronic City, Bommanahalli, HSR",
                        "AVAILABLE", new BigDecimal("300"), new BigDecimal("1100"), new BigDecimal("55000"), 4.7,
                        "Electronic City Villa Repainting", "Bengaluru", 2025, new BigDecimal("190000")),
                createProf("Babu Rao", "PAINTER", "Royale Play Textures & Enamel Painting", 7,
                        "Certified Painter", "Stencils, Waterproof Primer, Exterior Apex",
                        "+91-9849200116", "baburao.p@example.in", "Hyderabad", "Kompally", "Kompally, Secunderabad",
                        "AVAILABLE", new BigDecimal("280"), new BigDecimal("1000"), new BigDecimal("45000"), 4.5,
                        "Kompally 3BHK Painting", "Hyderabad", 2024, new BigDecimal("120000")),
                createProf("Basavaraj M", "MASON", "Brickwork, Plastering & Tile Laying Specialist", 14,
                        "Senior Mason", "AAC Block Masonry, Vitrified Tile Laying, Granite Work",
                        "+91-9845200117", "basavaraj.m@example.in", "Mysuru", "Bogadi", "Mysuru City",
                        "AVAILABLE", null, new BigDecimal("1300"), new BigDecimal("75000"), 4.8,
                        "Bogadi 40x60 House Masonry", "Mysuru", 2024, new BigDecimal("1200000")),
                createProf("Selvam R", "MASON", "Stone Cladding & Precision Floor Tiling", 10,
                        "Master Mason", "Italian Marble Laying, Epoxy Grouting, Staircase Granite",
                        "+91-9840200118", "selvam.m@example.in", "Chennai", "Velachery", "Velachery, Guindy, Adyar",
                        "AVAILABLE", null, new BigDecimal("1400"), new BigDecimal("80000"), 4.7,
                        "Adyar Marble Flooring", "Chennai", 2025, new BigDecimal("500000")),
                createProf("Raju Naik", "LABOURER", "Site Preparation, Concrete Mixing & Material Handling", 6,
                        "Experienced Construction Helper", "Excavation, Curing, Material Shifting, Bar Bending Support",
                        "+91-9845200119", "raju.naik@example.in", "Bengaluru", "Kanakapura Road", "South Bengaluru",
                        "AVAILABLE", null, new BigDecimal("750"), null, 4.4,
                        "Kanakapura Villa Site Work", "Bengaluru", 2024, new BigDecimal("300000")),
                createProf("Shankar Reddy", "LABOURER", "RCC Centering & Curing Team", 8,
                        "Site Support Crew Lead", "Shuttering Support, Concrete Pouring, Site Cleanup",
                        "+91-9849200120", "shankar.r@example.in", "Hyderabad", "Uppal", "Uppal, LB Nagar",
                        "ON_PROJECT", null, new BigDecimal("800"), null, 4.5,
                        "Uppal Commercial Slab Work", "Hyderabad", 2025, new BigDecimal("450000"))
        );
        professionalRepository.saveAll(professionals);
    }

    private Professional createProf(String name, String category, String spec, int exp, String qual, String skills,
                                    String phone, String email, String city, String loc, String areas,
                                    String status, BigDecimal hourly, BigDecimal daily, BigDecimal project, double rating,
                                    String projTitle, String projCity, int projYear, BigDecimal projVal) {
        Professional p = new Professional();
        p.setFullName(name);
        p.setCategory(category);
        p.setSpecialization(spec);
        p.setExperienceYears(exp);
        p.setQualification(qual);
        p.setSkills(skills);
        p.setDescription(exp + "+ years experienced " + category.toLowerCase().replace('_', ' ') + " specializing in " + spec + ".");
        p.setContactNumber(phone);
        p.setEmail(email);
        p.setCity(city);
        p.setLocation(loc);
        p.setServiceAreas(areas);
        p.setAvailabilityStatus(status);
        p.setHourlyRate(hourly);
        p.setDailyRate(daily);
        p.setProjectRate(project);
        p.setRating(rating);
        p.setProfileImageUrl("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d");
        p.addProject(new ProfessionalProject(projTitle, projCity, projYear, projVal, "Completed on schedule with high quality."));
        return p;
    }

    private void seedInteriorColours() {
        List<InteriorColour> colours = List.of(
                // 1. Whites & Neutrals
                new InteriorColour("Pure Alabaster", "#FAFAFA", "rgb(250, 250, 250)", "Whites & Neutrals", "Crisp White", "Clean, bright white ideal for ceilings and minimalist walls.", "Living room, Bedroom, Kitchen, Bathroom", "Minimal, Modern"),
                new InteriorColour("Chalk White", "#ECEBE7", "rgb(236, 235, 231)", "Whites & Neutrals", "Soft White", "Soft matte off-white with zero glare.", "Living room, Bedroom", "Minimal, Modern"),
                new InteriorColour("Warm Ivory", "#F4F2EE", "rgb(244, 242, 238)", "Whites & Neutrals", "Warm White", "Inviting ivory shade for Indian daylight.", "Living room, Kitchen, Dining", "Modern, Classic"),
                new InteriorColour("Cotton Whisper", "#F6F4EF", "rgb(246, 244, 239)", "Whites & Neutrals", "Warm Neutral", "Subtle warm white for ceilings and trim.", "Bedroom, Living room", "Classic, Boho"),
                new InteriorColour("Soft Greige", "#D9D4CC", "rgb(217, 212, 204)", "Whites & Neutrals", "Greige", "Balanced grey-beige neutral that pairs with teak and walnut.", "Living room, Bedroom", "Modern, Contemporary"),

                // 2. Beige & Cream
                new InteriorColour("Sandalwood Cream", "#EBE6DA", "rgb(235, 230, 218)", "Beige & Cream", "Cream", "Warm heritage cream inspired by natural sandalwood.", "Living room, Bedroom", "Classic, Luxury"),
                new InteriorColour("Warm Sand", "#D8D3C8", "rgb(216, 211, 200)", "Beige & Cream", "Beige", "Soft sandy neutral for vitrified tiles and walls.", "Living room, Bathroom", "Minimal, Modern"),
                new InteriorColour("Sandy Plaster", "#E3CDB4", "rgb(227, 205, 180)", "Beige & Cream", "Warm Beige", "Earthy plaster tone suited for boho and coastal homes.", "Living room, Bedroom", "Boho, Traditional"),
                new InteriorColour("Almond Milk", "#F3ECE1", "rgb(243, 236, 225)", "Beige & Cream", "Cream", "Light creamy tint for airy bedrooms.", "Bedroom, Kitchen", "Boho, Minimal"),
                new InteriorColour("Natural Linen", "#C9B79C", "rgb(201, 183, 156)", "Beige & Cream", "Oatmeal", "Rich linen beige for upholstery and matte cabinetry.", "Living room, Bedroom", "Minimal, Boho"),

                // 3. Grey
                new InteriorColour("Pebble Grey", "#C5C6C7", "rgb(197, 198, 199)", "Grey", "Light Grey", "Versatile cool-neutral grey for modern apartments.", "Living room, Kitchen", "Modern, Minimal"),
                new InteriorColour("Stone Taupe", "#A89F91", "rgb(168, 159, 145)", "Grey", "Warm Grey", "Sophisticated stone grey for marble-look floors.", "Living room, Bathroom", "Luxury, Modern"),
                new InteriorColour("Slate Mist", "#8F8576", "rgb(143, 133, 118)", "Grey", "Charcoal Taupe", "Grounded mid-tone grey for flooring and feature walls.", "Living room, Kitchen", "Classic, Contemporary"),
                new InteriorColour("Graphite Ash", "#54585A", "rgb(84, 88, 90)", "Grey", "Dark Grey", "Bold architectural grey for kitchen cabinets and doors.", "Kitchen, Living room", "Modern, Luxury"),
                new InteriorColour("Charcoal Ink", "#1F1F1F", "rgb(31, 31, 31)", "Grey", "Charcoal", "Crisp near-black accent for minimalist hardware and frames.", "Living room, Bathroom", "Minimal, Modern"),

                // 4. Browns & Wooden Tones
                new InteriorColour("Light Oak", "#B9A58C", "rgb(185, 165, 140)", "Browns & Wooden Tones", "Light Wood", "Natural light oak tone for laminate flooring and furniture.", "Living room, Bedroom", "Modern, Minimal"),
                new InteriorColour("Golden Teak", "#C6A27A", "rgb(198, 162, 122)", "Browns & Wooden Tones", "Teak", "Warm honey-teak shade for Indian woodwork and doors.", "Living room, Bedroom", "Boho, Traditional"),
                new InteriorColour("Warm Walnut", "#8A6A4A", "rgb(138, 106, 74)", "Browns & Wooden Tones", "Walnut", "Rich walnut veneer tone for TV units and wardrobes.", "Living room, Bedroom, Kitchen", "Modern, Contemporary"),
                new InteriorColour("Natural Cane", "#9A6B43", "rgb(154, 107, 67)", "Browns & Wooden Tones", "Rattan Brown", "Earthy caramel wood tone for cane and teak furniture.", "Living room, Dining", "Boho, Traditional"),
                new InteriorColour("Deep Mahogany", "#5C4332", "rgb(92, 67, 50)", "Browns & Wooden Tones", "Mahogany", "Classic dark stained wood for raised-panel doors.", "Living room, Bedroom", "Classic, Luxury"),

                // 5. Blues
                new InteriorColour("Nordic Sky", "#BFD7EA", "rgb(191, 215, 234)", "Blues", "Soft Blue", "Breezy sky blue for kids rooms and sunlit bedrooms.", "Bedroom, Bathroom", "Minimal, Contemporary"),
                new InteriorColour("Coastal Teal", "#2F6F6A", "rgb(47, 111, 106)", "Blues", "Teal", "Balanced blue-green accent for sofas and feature walls.", "Living room, Bedroom", "Modern, Contemporary"),
                new InteriorColour("Aegean Slate", "#4A6FA5", "rgb(74, 111, 165)", "Blues", "Mid Blue", "Calm denim blue for study spaces and accent chairs.", "Bedroom, Living room", "Modern, Classic"),
                new InteriorColour("Midnight Indigo", "#1D3557", "rgb(29, 53, 87)", "Blues", "Navy Blue", "Deep indigo for dramatic accent walls and kitchen islands.", "Living room, Kitchen", "Luxury, Modern"),
                new InteriorColour("Prussian Blue", "#1B2A4A", "rgb(27, 42, 74)", "Blues", "Royal Navy", "Rich heritage blue that pairs beautifully with brass.", "Living room, Bedroom", "Luxury, Classic"),

                // 6. Greens
                new InteriorColour("Pale Sage", "#CFD8D6", "rgb(207, 216, 214)", "Greens", "Sage", "Calming grey-green for wainscoted living rooms.", "Living room, Bedroom", "Classic, Minimal"),
                new InteriorColour("Eucalyptus Leaf", "#A3B18A", "rgb(163, 177, 138)", "Greens", "Muted Green", "Organic botanical green for restful bedrooms.", "Bedroom, Kitchen", "Boho, Modern"),
                new InteriorColour("Olive Grove", "#6B705C", "rgb(107, 112, 92)", "Greens", "Olive", "Earthy olive shade for modular kitchen shutters.", "Kitchen, Dining", "Contemporary, Boho"),
                new InteriorColour("Deep Forest", "#2C3A3A", "rgb(44, 58, 58)", "Greens", "Forest Green", "Moody green-grey for luxury fluted wall panels.", "Living room, Bedroom", "Luxury, Modern"),
                new InteriorColour("Emerald Velvet", "#1B4332", "rgb(27, 67, 50)", "Greens", "Jewel Green", "Opulent emerald for accent sofas and headboards.", "Living room, Bedroom", "Luxury"),

                // 7. Reds & Terracotta
                new InteriorColour("Sunbaked Terracotta", "#B4533C", "rgb(180, 83, 60)", "Reds & Terracotta", "Terracotta", "Warm clay red for boho accent walls and tiles.", "Living room, Balcony", "Boho, Traditional"),
                new InteriorColour("Burnt Sienna", "#A44A3F", "rgb(164, 74, 63)", "Reds & Terracotta", "Rust", "Earthy rust tone that complements cane and teak.", "Living room, Dining", "Boho, Classic"),
                new InteriorColour("Wine Heritage", "#8A2F3A", "rgb(138, 47, 58)", "Reds & Terracotta", "Wine Red", "Regal maroon accent for classic upholstery and drapes.", "Living room, Bedroom", "Classic, Luxury"),
                new InteriorColour("Coral Clay", "#D97A6C", "rgb(217, 122, 108)", "Reds & Terracotta", "Coral", "Warm terracotta-pink for lively dining spaces.", "Dining, Bedroom", "Contemporary, Boho"),
                new InteriorColour("Crimson Velvet", "#6E1E2A", "rgb(110, 30, 42)", "Reds & Terracotta", "Burgundy", "Deep jewel burgundy for luxury statement pieces.", "Living room", "Luxury, Classic"),

                // 8. Yellows
                new InteriorColour("Buttercream", "#F6E7CB", "rgb(246, 231, 203)", "Yellows", "Soft Yellow", "Gentle sunlit cream-yellow for bright kitchens.", "Kitchen, Living room", "Classic, Boho"),
                new InteriorColour("Marigold Glow", "#E9B44C", "rgb(233, 180, 76)", "Yellows", "Mustard Yellow", "Festive Indian marigold accent for cushions and decor.", "Living room, Dining", "Boho, Traditional"),
                new InteriorColour("Mustard Ochre", "#C8963E", "rgb(200, 150, 62)", "Yellows", "Ochre", "Warm earthy ochre for accent chairs and art.", "Living room, Bedroom", "Boho, Contemporary"),
                new InteriorColour("Antique Brass", "#C19A4B", "rgb(193, 154, 75)", "Yellows", "Gold Brass", "Metallic warm gold for luxury inlays and lighting.", "Living room, Bathroom", "Luxury"),
                new InteriorColour("Saffron Honey", "#D99B26", "rgb(217, 155, 38)", "Yellows", "Amber", "Vibrant warm amber for traditional accents.", "Living room", "Traditional, Boho"),

                // 9. Pastels
                new InteriorColour("Blush Rose", "#EED6D3", "rgb(238, 214, 211)", "Pastels", "Pastel Pink", "Delicate dusty rose for serene bedrooms.", "Bedroom", "Modern, Boho"),
                new InteriorColour("Mint Whisper", "#D8EFE6", "rgb(216, 239, 230)", "Pastels", "Pastel Mint", "Fresh mint pastel for kids rooms and bathrooms.", "Bedroom, Bathroom", "Contemporary, Minimal"),
                new InteriorColour("Lavender Mist", "#E2DCEB", "rgb(226, 220, 235)", "Pastels", "Pastel Lilac", "Soft calming lavender for cozy reading nooks.", "Bedroom", "Minimal, Contemporary"),
                new InteriorColour("Peach Sorbet", "#F7D9C4", "rgb(247, 217, 196)", "Pastels", "Pastel Peach", "Warm sunlit peach for cheerful walls.", "Bedroom, Dining", "Boho, Contemporary"),
                new InteriorColour("Powder Periwinkle", "#D6E2F0", "rgb(214, 226, 240)", "Pastels", "Pastel Blue", "Airy pastel blue for compact rooms.", "Bedroom, Bathroom", "Minimal, Modern"),

                // 10. Dark & Luxury Shades
                new InteriorColour("Espresso Walnut", "#4A3426", "rgb(74, 52, 38)", "Dark & Luxury Shades", "Dark Brown", "Deep espresso wood finish for luxury cabinetry.", "Living room, Kitchen", "Luxury, Classic"),
                new InteriorColour("Obsidian Matte", "#16181D", "rgb(22, 24, 29)", "Dark & Luxury Shades", "Matte Black", "Ultra-modern matte black for fixtures and frames.", "Bathroom, Kitchen", "Luxury, Modern"),
                new InteriorColour("Royal Plum", "#3D2645", "rgb(61, 38, 69)", "Dark & Luxury Shades", "Deep Plum", "Rich aubergine for statement velvet seating.", "Living room, Bedroom", "Luxury"),
                new InteriorColour("Deep Teal Velvet", "#123C42", "rgb(18, 60, 66)", "Dark & Luxury Shades", "Dark Teal", "Hotel-suite dark teal for dramatic accent walls.", "Living room, Bedroom", "Luxury, Modern"),
                new InteriorColour("Bronze Umber", "#3B2F2F", "rgb(59, 47, 47)", "Dark & Luxury Shades", "Bronze", "Dark metallic umber for luxury doors and trim.", "Living room, Entryway", "Luxury, Classic")
        );
        interiorColourRepository.saveAll(colours);
    }
}
