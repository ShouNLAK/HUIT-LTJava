package com.example.baiontap.Repository;

import com.example.baiontap.Model.MonAn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonAnRepository extends JpaRepository<MonAn, Integer> {
    List<MonAn> findByTenMonContainingIgnoreCase(String tenMon);

    List<MonAn> findByDanhMuc(String danhMuc);

    List<MonAn> findByTenMonContainingIgnoreCaseAndDanhMuc(String tenMon, String danhMuc);
}
