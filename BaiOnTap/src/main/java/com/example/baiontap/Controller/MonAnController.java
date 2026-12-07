package com.example.baiontap.Controller;

import com.example.baiontap.Model.MonAn;
import com.example.baiontap.Service.MonAnService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Controller
public class MonAnController {
    private final MonAnService monAnService;

    public MonAnController(MonAnService monAnService) {
        this.monAnService = monAnService;
    }

    @GetMapping("/")
    public String trangChu() {
        return "redirect:/mon-an";
    }

    @GetMapping("/mon-an")
    public String danhSach(@RequestParam(value = "keyword", required = false) String keyword,
                           @RequestParam(value = "danhMuc", required = false) String danhMuc,
                           Model model) {
        List<MonAn> dsMonAn = monAnService.timKiem(keyword, danhMuc);
        model.addAttribute("dsMonAn", dsMonAn);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("danhMuc", danhMuc != null ? danhMuc : "");
        return "list";
    }

    @GetMapping("/mon-an/them")
    public String formThem(Model model) {
        model.addAttribute("monAn", new MonAn());
        return "form";
    }

    @GetMapping("/mon-an/sua/{id}")
    public String formSua(@PathVariable("id") Integer id, Model model) {
        MonAn monAn = monAnService.timTheoMa(id);
        if (monAn == null) {
            return "redirect:/mon-an";
        }
        model.addAttribute("monAn", monAn);
        return "form";
    }

    @PostMapping("/mon-an/luu")
    public String luuMonAn(@Valid @ModelAttribute("monAn") MonAn monAn,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "form";
        }
        monAnService.luu(monAn);
        redirectAttributes.addFlashAttribute("thongBao", "Đã lưu thành công");
        return "redirect:/mon-an";
    }

    @PostMapping("/mon-an/xoa/{id}")
    public String xoaMonAn(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        monAnService.xoa(id);
        redirectAttributes.addFlashAttribute("thongBao", "Đã xóa thành công");
        return "redirect:/mon-an";
    }

    @GetMapping("/mon-an/thong-ke")
    public String thongKe(Model model) {
        long batDau = System.currentTimeMillis();
        List<MonAn> dsMonAn = monAnService.layTatCa();
        final String[] tenLuong = new String[2];

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> tacVuTongPhan = executor.submit(new Callable<Integer>() {
                @Override
                public Integer call() throws Exception {
                    tenLuong[0] = Thread.currentThread().getName();
                    Thread.sleep(1000);
                    int tongPhan = 0;
                    for (MonAn mon : dsMonAn) {
                        if (mon.getSoPhanConLai() != null) {
                            tongPhan += mon.getSoPhanConLai();
                        }
                    }
                    return tongPhan;
                }
            });

            Future<Double> tacVuTongGiaTri = executor.submit(new Callable<Double>() {
                @Override
                public Double call() throws Exception {
                    tenLuong[1] = Thread.currentThread().getName();
                    Thread.sleep(1000);
                    double tongGiaTri = 0;
                    for (MonAn mon : dsMonAn) {
                        if (mon.getSoPhanConLai() != null && mon.getDonGia() != null) {
                            tongGiaTri += mon.getSoPhanConLai() * mon.getDonGia();
                        }
                    }
                    return tongGiaTri;
                }
            });

            Integer tongSoPhan = tacVuTongPhan.get();
            Double tongGiaTri = tacVuTongGiaTri.get();
            long thoiGianXuLy = System.currentTimeMillis() - batDau;

            model.addAttribute("tongSoPhan", tongSoPhan);
            model.addAttribute("luong1", tenLuong[0]);
            model.addAttribute("tongGiaTri", tongGiaTri);
            model.addAttribute("luong2", tenLuong[1]);
            model.addAttribute("thoiGianXuLy", thoiGianXuLy);
        } catch (Exception e) {
            model.addAttribute("loi", "Lỗi xử lý thống kê: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
        return "thong-ke";
    }

    @GetMapping("/mon-an/tra-cuu")
    public String trangTraCuu() {
        return "tra-cuu";
    }

    @PostMapping("/mon-an/tra-cuu")
    public String xuLyTraCuu(@RequestParam(value = "maMon", required = false) String maMon, Model model) {
        String maGui = (maMon != null) ? maMon.trim() : "";
        model.addAttribute("maMon", maGui);

        try (Socket socket = new Socket("localhost", 6060);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(5000);
            out.println(maGui);
            String ketQua = in.readLine();
            if (ketQua == null) {
                ketQua = "KHONG_TIM_THAY";
            }
            model.addAttribute("ketQua", ketQua);
        } catch (IOException e) {
            model.addAttribute("loiKetNoi", "Không thể kết nối Socket server cổng 6060: " + e.getMessage());
        }
        return "tra-cuu";
    }
}
