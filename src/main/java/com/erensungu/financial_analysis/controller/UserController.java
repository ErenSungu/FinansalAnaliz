package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.entity.User;
import com.erensungu.financial_analysis.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users") // http://localhost:8080/api/users
public class UserController {

    private final UserService userService;  // Service sınıfı içeri aktarılıyor.

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // Tüm kullanıcıları getir (GET)
    @GetMapping
    public List<User> getAllUsers() {

        return userService.getAllUsers();
    }

    // X ID'li kullanıcıyı getir (GET)
    // Örnek adres: http://localhost:8080/api/users/1
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {

        return userService.getUserById(id);
    }

    // Yeni bir kullanıcıyı kaydet (POST)
    @PostMapping
    public User createUser(@RequestBody User user) {
        // @RequestBody: İnternetten gelen JSON formatındaki veriyi al, Java'daki User nesnesine çevir demek.
        return userService.createUser(user);
    }

    // Mevcut bir kullanıcıyı güncelle (PUT)
    // Adres: http://localhost:8080/api/users/1
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        // Önce kullanıcıyı buluyoruz
        User user = userService.getUserById(id);

        // Yeni bilgileri set ediyoruz.
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setEmail(userDetails.getEmail());

        // Güncellenmiş halini kaydediyoruz.
        return userService.createUser(user);
    }

    // Bir kullanıcıyı sil (DELETE)
    // Adres: http://localhost:8080/api/users/1
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return id + " ID'li kullanıcı başarıyla silindi.";
    }

    // Kullanıcının durumunu (Aktif/Pasif) değiştirme (PATCH)
    // Adres örneği: http://localhost:8080/api/users/1/status?isActive=false
    @PatchMapping("/{id}/status")
    public User changeUserStatus(@PathVariable Long id, @RequestParam boolean isActive) {
        return userService.changeUserStatus(id, isActive);
    }
}