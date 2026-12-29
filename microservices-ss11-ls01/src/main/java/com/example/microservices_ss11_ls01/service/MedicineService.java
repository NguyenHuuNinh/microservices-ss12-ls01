package com.example.microservices_ss11_ls01.service;

import com.example.microservices_ss11_ls01.entity.Medicine;
import com.example.microservices_ss11_ls01.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final RedissonClient redissonClient;

    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        System.out.println(">>> Đang truy vấn Database cho thuốc ID = " + id);
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc ID: " + id));
    }

    public Medicine createMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        Medicine existing = medicineRepository.findById(medicine.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc ID: " + medicine.getId()));

        existing.setName(medicine.getName());
        existing.setCategory(medicine.getCategory());
        existing.setPrice(medicine.getPrice());
        existing.setDescription(medicine.getDescription());
        existing.setQuantity(medicine.getQuantity());

        System.out.println(">>> Đang cập nhật Database và XÓA CACHE cho thuốc ID = " + medicine.getId());
        return medicineRepository.save(existing);
    }

    public String sellMedicine(Long id) {
        String lockKey = "lock:medicine:" + id;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Chờ tối đa 3 giây để lấy lock, giữ lock trong 5 giây
            boolean isLocked = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!isLocked) {
                return "Hệ thống đang bận, vui lòng thử lại!";
            }

            Medicine medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc ID: " + id));

            if (medicine.getQuantity() == null || medicine.getQuantity() <= 0) {
                return "Sản phẩm đã hết hàng!";
            }

            medicine.setQuantity(medicine.getQuantity() - 1);
            medicineRepository.save(medicine);

            return "Thanh toán thành công thuốc: " + medicine.getName();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Lỗi gián đoạn khi xử lý giao dịch!";
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}