package com.comp5348.group06.onlinestore.data;

import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Warehouse;
import com.comp5348.group06.onlinestore.model.WarehouseItem;
import com.comp5348.group06.onlinestore.repository.CustomerRepository;
import com.comp5348.group06.onlinestore.repository.ItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ItemRepository itemRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseItemRepository warehouseItemRepository;
    private PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    @Autowired
    public DataInitializer(ItemRepository itemRepository, CustomerRepository customerRepository, WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, PasswordEncoder passwordEncoder) {
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.warehouseRepository = warehouseRepository;
        this.warehouseItemRepository = warehouseItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        String username = "customer";
        Optional<Customer> existingCustomer = customerRepository.findByUsername(username);
        if (!existingCustomer.isPresent()) {
            Customer customer = new Customer(username, passwordEncoder.encode("COMP5348"), "comp5348@example.com","534806000", "group06", "comp5348");
            customerRepository.save(customer);
        } else {
            System.out.println("Customer already exists: " + existingCustomer.get().getUsername());
        }

        if (itemRepository.count() == 0) {
            Item laptop = new Item("Laptop", "Electronics", 1299.99, "A high-performance laptop.", "/category/laptop.png");
            Item smartphone = new Item("Smartphone", "Electronics", 799.99, "A latest model smartphone.", "/category/phone.png");
            Item tablet = new Item("Tablet", "Electronics", 499.99, "A lightweight tablet.", "/category/pad.png");
            Item smartwatch = new Item("Smartwatch", "Electronics", 299.99, "A smartwatch with various features.", "/category/watch.png");
            Item headphone = new Item("Headphone", "Accessories", 149.99, "Noise-cancelling headphones.", "/category/headphone.png");
            Item keyboard = new Item("Keyboard", "Accessories", 89.99, "A mechanical keyboard.", "/category/keyboard.png");
            Item camera = new Item("Camera", "Electronics", 599.99, "A DSLR camera.", "/category/camera.png");
            Item television = new Item("Television", "Electronics", 1499.99, "A 4K Ultra HD television.", "/category/tv.png");

            itemRepository.save(laptop);
            itemRepository.save(smartphone);
            itemRepository.save(tablet);
            itemRepository.save(smartwatch);
            itemRepository.save(headphone);
            itemRepository.save(keyboard);
            itemRepository.save(camera);
            itemRepository.save(television);

            Warehouse warehouse1 = new Warehouse("Main Warehouse", "Sydney", "123 Warehouse St", "0123456789", "warehouse1@example.com");
            Warehouse warehouse2 = new Warehouse("Secondary Warehouse", "Melbourne", "456 Warehouse Rd", "0987654321", "warehouse2@example.com");
            Warehouse warehouse3 = new Warehouse("Tertiary Warehouse", "Brisbane", "789 Warehouse Ave", "1234567890", "warehouse3@example.com");

            warehouseRepository.save(warehouse1);
            warehouseRepository.save(warehouse2);
            warehouseRepository.save(warehouse3);

            List<Item> items = itemRepository.findAll();
            for (Item item : items) {
                int quantityWarehouse1 = random.nextInt(46) + 5; // 5 到 50
                int quantityWarehouse2 = random.nextInt(46) + 5; // 5 到 50
                int quantityWarehouse3 = random.nextInt(46) + 5; // 5 到 50

                // 为每个仓库生成相应的 WarehouseItem
                warehouseItemRepository.save(new WarehouseItem(warehouse1, item, quantityWarehouse1));
                warehouseItemRepository.save(new WarehouseItem(warehouse2, item, quantityWarehouse2));
                warehouseItemRepository.save(new WarehouseItem(warehouse3, item, quantityWarehouse3));
            }

            calculateTotalStockForItems();

        }
    }
    private void calculateTotalStockForItems() {
        List<Item> items = itemRepository.findAll();
        for (Item item : items) {
            int totalStock = warehouseItemRepository.findAllByItem(item)
                    .stream()
                    .mapToInt(WarehouseItem::getStock)
                    .sum();
            item.setTotalStock(totalStock);
            itemRepository.save(item);
        }
    }

}
