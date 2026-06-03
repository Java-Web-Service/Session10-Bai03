package com.bai03.service;

import com.bai03.entity.Product;
import com.bai03.entity.WarehouseKeeper;
import com.bai03.repository.ProductRepository;
import com.bai03.repository.WarehouseKeeperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;
    private final WarehouseKeeperRepository keeperRepository;

    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public WarehouseKeeper createKeeper(WarehouseKeeper keeper) {
        return keeperRepository.save(keeper);
    }

    @Transactional
    public void importInventory(String sku, Long quantity, Long keeperId) {
        validateKeeper(keeperId);
        int updatedRows = productRepository.importStock(sku, quantity);
        if (updatedRows == 0) {
            throw new IllegalArgumentException("Không tìm thấy mã SKU sản phẩm: " + sku);
        }
    }

    @Transactional
    public void exportInventory(String sku, Long quantity, Long keeperId) {
        validateKeeper(keeperId);
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU sản phẩm: " + sku));

        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
        }

        productRepository.exportStock(sku, quantity);
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productRepository.findByQuantityLessThan(5L);
    }

    private void validateKeeper(Long keeperId) {
        if (!keeperRepository.existsById(keeperId)) {
            throw new IllegalArgumentException("Nhân viên điều phối kho mang ID: " + keeperId + " không tồn tại!");
        }
    }
}