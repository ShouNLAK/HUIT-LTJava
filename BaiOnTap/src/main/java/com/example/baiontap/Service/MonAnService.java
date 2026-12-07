package com.example.baiontap.Service;

import com.example.baiontap.Model.MonAn;
import com.example.baiontap.Repository.MonAnRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MonAnService {
    private final MonAnRepository monAnRepository;

    public MonAnService(MonAnRepository monAnRepository) {
        this.monAnRepository = monAnRepository;
    }

    public List<MonAn> layTatCa() {
        return monAnRepository.findAll();
    }

    public MonAn timTheoMa(Integer maMon) {
        if (maMon == null) {
            return null;
        }
        return monAnRepository.findById(maMon).orElse(null);
    }

    public MonAn luu(MonAn monAn) {
        return monAnRepository.save(monAn);
    }

    public void xoa(Integer maMon) {
        if (maMon != null && monAnRepository.existsById(maMon)) {
            monAnRepository.deleteById(maMon);
        }
    }

    public List<MonAn> timKiem(String tuKhoa, String danhMuc) {
        String kw = (tuKhoa != null) ? tuKhoa.trim() : "";
        String dm = (danhMuc != null) ? danhMuc.trim() : "";

        boolean coTuKhoa = !kw.isEmpty();
        boolean coDanhMuc = !dm.isEmpty() && !dm.equals("Tất cả");

        if (coTuKhoa && coDanhMuc) {
            return monAnRepository.findByTenMonContainingIgnoreCaseAndDanhMuc(kw, dm);
        }
        if (coTuKhoa) {
            return monAnRepository.findByTenMonContainingIgnoreCase(kw);
        }
        if (coDanhMuc) {
            return monAnRepository.findByDanhMuc(dm);
        }
        return monAnRepository.findAll();
    }
}
