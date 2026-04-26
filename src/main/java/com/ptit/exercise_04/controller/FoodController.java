package com.ptit.exercise_04.controller;

import com.ptit.exercise_04.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class FoodController {
    // Danh sách tạm lưu trữ dữ liệu
    private static final List<Food> foodList = new ArrayList<>();
    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";

    @ModelAttribute("food")
    public Food setUpFood() {
        return new Food();
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/merchant/food/add";
    }

    @GetMapping("/merchant/food/add")
    public String showAddFoodForm(Model model) {
        return "food/food-add-form";
    }

    @PostMapping("/merchant/food/save")
    public String saveFood(@ModelAttribute Food food,
                           @RequestParam("image") MultipartFile file,
                           Model model,
                           RedirectAttributes redirectAttributes) { // Thêm RedirectAttributes
        try {
            if (food.getPrice() < 0) {
                model.addAttribute("error", "Lỗi: Giá tiền không được âm!");
                return "food/food-add-form";
            }

            if (file.isEmpty()) {
                model.addAttribute("error", "Lỗi: Vui lòng đính kèm hình ảnh món ăn!");
                return "food/food-add-form";
            }

            String fileName = file.getOriginalFilename();
            if (fileName == null || !fileName.toLowerCase().matches(".*\\.(jpg|jpeg|png)$")) {
                model.addAttribute("error", "Lỗi: Chỉ chấp nhận định dạng ảnh hợp lệ (.jpg, .jpeg, .png)!");
                return "food/food-add-form";
            }

            File directory = new File(UPLOAD_DIR);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Sinh tên file duy nhất tránh ghi đè (Cách 1: dùng timestamp)
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;

            // Nếu muốn dùng UUID thì thay bằng:
            // String uniqueFileName = java.util.UUID.randomUUID().toString() + "_" + fileName;

            File destinationFile = new File(UPLOAD_DIR + uniqueFileName);
            file.transferTo(destinationFile);

            // Cập nhật đường dẫn file vật lý vào object
            food.setImagePath(destinationFile.getAbsolutePath());

            // Thêm vào danh sách tạm và lấy vị trí index làm "ID"
            int foodId = foodList.size();
            foodList.add(food);

            // Truyền thông báo thành công (chỉ tồn tại sau 1 lần redirect)
            redirectAttributes.addFlashAttribute("successMessage", "Thêm món ăn thành công!");

            // Redirect sang trang chi tiết, truyền id qua tham số URL
            return "redirect:/merchant/food/detail?id=" + foodId;

        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("error", "Lỗi hệ thống khi lưu file: " + e.getMessage());
            return "food/food-add-form";
        }
    }

    // Endpoint mới để xem chi tiết
    @GetMapping("/merchant/food/detail")
    public String showFoodDetail(@RequestParam("id") int id, Model model) {
        // Kiểm tra xem id có hợp lệ trong danh sách tạm không
        if (id >= 0 && id < foodList.size()) {
            Food food = foodList.get(id);
            model.addAttribute("food", food);
            return "food/food-detail";
        }
        // Nếu không tìm thấy, quay về trang thêm
        return "redirect:/merchant/food/add";
    }
}