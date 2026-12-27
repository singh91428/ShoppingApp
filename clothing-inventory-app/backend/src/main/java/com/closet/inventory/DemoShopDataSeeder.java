package com.closet.inventory;

import com.closet.inventory.infrastructure.persistence.ShopLicenseRecord;
import com.closet.inventory.infrastructure.persistence.ShopRecord;
import com.closet.inventory.infrastructure.persistence.jpa.ShopJpaRepository;
import com.closet.inventory.infrastructure.persistence.jpa.ShopLicenseJpaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Optional, idempotent demo directory seed. Enable explicitly with app.demo-data=true. */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoShopDataSeeder implements ApplicationRunner {
    private record Listing(String name, String category, String address, String phone,
                           String opening, String closing) {}

    private static final String TOWN = "Daltonganj";
    private static final String NOTE = "Public directory sample. Please confirm shop details before visiting.";
    private final ShopJpaRepository shops;
    private final ShopLicenseJpaRepository licenses;

    public DemoShopDataSeeder(ShopJpaRepository shops, ShopLicenseJpaRepository licenses) {
        this.shops = shops;
        this.licenses = licenses;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Listing> listings = List.of(
            // Carpenter / furniture
            new Listing("POJ Furniture", "FURNITURE", "Near Bhagwati Hospital, Ranchi Road, Redma", "9905900127", "10:00", "20:00"),
            new Listing("POS Furniture", "FURNITURE", "Daltonganj", "", "", ""),
            // Paint and hardware dealers
            new Listing("Akash Hardware Stores", "PAINT_SHOP", "Navketan Complex (Tinkunj), near G.P.O.", "9430126908", "10:30", "20:00"),
            new Listing("Banshiram Agrawal", "PAINT_SHOP", "Thana Road", "7209799592", "", ""),
            new Listing("Bharat Hardware", "PAINT_SHOP", "Ladigarh Complex, Subzi Market", "9430715226", "10:30", "20:00"),
            new Listing("Hindustan Hardware", "PAINT_SHOP", "Kaniram Chowk, near Bazar Post Office", "9308693049", "", ""),
            new Listing("Janta Paints", "PAINT_SHOP", "Jain Mandir Road", "", "", ""),
            new Listing("National Hardware and Sanitation", "PAINT_SHOP", "Ward No. 10, near Green Land Convent School", "", "", ""),
            new Listing("Somu Hardware", "PAINT_SHOP", "Daltonganj", "", "", ""),
            new Listing("Nisha Traders", "PAINT_SHOP", "Daltonganj", "", "", ""),
            new Listing("Palamu Paints & Hardware", "PAINT_SHOP", "Daltonganj", "", "", ""),
            new Listing("Dwarika Home Hardware & Paints", "PAINT_SHOP", "Daltonganj", "", "", ""),
            // Fuel stations
            new Listing("Tiwari Fuel Centre", "PETROL_PUMP", "Ward No. 20, Sudna, Medininagar", "9470179150", "06:00", "22:00"),
            new Listing("Sheo Fuel Centre", "PETROL_PUMP", "Belwatikar, Nimia", "", "04:00", "22:00"),
            new Listing("Shri Badri Vishal Fuel Centre", "PETROL_PUMP", "Aurangabad Road", "9430165444", "", ""),
            new Listing("Singra Fuel Station", "PETROL_PUMP", "NH 75, Singra Kala", "7992371424", "", ""),
            new Listing("Ganeshlal Dharamchand", "PETROL_PUMP", "Redma", "8051434343", "", ""),
            new Listing("Kamal Vimal Filling Station", "PETROL_PUMP", "Panki Road, Redma", "9431339471", "", ""),
            new Listing("Rampratap Basudeo Prasad", "PETROL_PUMP", "Belwatika", "7004903071", "05:00", "23:00"),
            new Listing("Chedilal Saraf HP", "PETROL_PUMP", "South Redma", "9155633560", "05:00", "23:00"),
            // Tile and marble
            new Listing("Sri Ram Marbles", "TILES_SHOP", "Industrial Estate, Sudna", "8879347552", "09:30", "19:30"),
            new Listing("Singh Marble and Sanitation", "TILES_SHOP", "Police Line Road, Sudna", "8920210808", "09:00", "18:00"),
            new Listing("Meera Marble", "TILES_SHOP", "Daltonganj", "", "", ""),
            // Electrical shops
            new Listing("Raza Electronic", "ELECTRIC_SHOP", "Vimla Market, near Rotary School, Station Road", "", "09:00", "20:30"),
            new Listing("Bansal Electricals", "ELECTRIC_SHOP", "Seva Sadan Road, Chah Muhan", "", "", ""),
            new Listing("Sangeet Electricals", "ELECTRIC_SHOP", "Redma Chowk, Chah Muhan", "", "", ""),
            new Listing("Singh Electric", "ELECTRIC_SHOP", "Ranchi Road, near Daltonganj College", "", "", ""),
            new Listing("Electrical Palace", "ELECTRIC_SHOP", "Vishnu Mandir Road", "", "", ""),
            new Listing("Bihar Electric", "ELECTRIC_SHOP", "Vishnu Mandir Road, Muslim Nagar", "", "", ""),
            new Listing("Palamu Electricals Works", "ELECTRIC_SHOP", "Bus Stand, Chah Muhan", "", "", ""),
            new Listing("Khushboo Electric", "ELECTRIC_SHOP", "Engineering Road, Daltonganj City", "", "", ""),
            new Listing("Zishan Electric", "ELECTRIC_SHOP", "Women College Road, Hamidganj", "", "", ""),
            // Clothing and footwear
            new Listing("Jockey Exclusive Store", "CLOTHING", "Head Post Office Road, near Palamu X-Ray", "6201398564", "10:00", "21:00"),
            new Listing("Bata Shoe Store", "CLOTHING", "Madan Mohan Road, near Murarka Readymade", "9546107079", "10:30", "21:30"),
            new Listing("V-Mart - Daltonganj Redma Chowk", "CLOTHING", "Plot No. 2616, Redma Chowk", "9334903953", "", ""),
            new Listing("The Arvind Store", "CLOTHING", "Saraogi Building, Engineering Road", "9661111111", "", ""),
            new Listing("Reliance Trends Daltonganj", "CLOTHING", "Redma Chowk", "", "", ""),
            // Other local retail
            new Listing("Reliance SMART Bazaar", "OTHER", "Ward No. 19, near Old Income Tax Office", "9771439586", "07:00", "21:00"),
            new Listing("Monty Tech Bazar", "OTHER", "Binod Singh Complex, Pachmuhan Chowk", "7004308973", "", "")
        );

        Map<String, ShopRecord> existing = shops.findAll().stream()
            .collect(Collectors.toMap(shop -> shop.name.trim().toLowerCase(Locale.ROOT), shop -> shop, (first, ignored) -> first));

        for (Listing listing : listings) {
            String key = listing.name().toLowerCase(Locale.ROOT);
            ShopRecord found = existing.get(key);
            if (found != null) {
                if (!found.category.equals(listing.category())) {
                    found.category = listing.category();
                    shops.saveAndFlush(found);
                }
                continue;
            }
            ShopRecord shop = new ShopRecord();
            shop.name = listing.name();
            shop.category = listing.category();
            shop.description = NOTE;
            shop.town = TOWN;
            shop.address = listing.address();
            shop.phone = listing.phone();
            shop.openingTime = emptyToNull(listing.opening());
            shop.closingTime = emptyToNull(listing.closing());
            shop.active = true;
            ShopRecord saved = shops.saveAndFlush(shop);

            ShopLicenseRecord license = new ShopLicenseRecord();
            license.shopId = saved.id;
            license.price = BigDecimal.ZERO;
            license.expiresOn = LocalDate.now().plusYears(1);
            license.active = true;
            licenses.save(license);
            existing.put(key, saved);
        }
    }

    private static String emptyToNull(String value) { return value.isBlank() ? null : value; }
}
