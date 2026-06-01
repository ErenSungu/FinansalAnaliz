package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.entity.User;
import com.erensungu.financial_analysis.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }



    public List<User> getAllUsers() {   // Sistemdeki tüm kullanıcıları liste halinde getir.
        return userRepository.findAll();
    }

    public User getUserById(Long id) {  // ID numarasına göre tek bir kullanıcıyı bul.
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hata: Kullanıcı bulunamadı! Aranan ID: " + id));
                // ID'de bir kullanıcı yoksa sistemin çökmemesi için hata (Exception) fırlatıyoruz.
    }

    public User createUser(User user) {     // Yeni bir kullanıcı oluştur ve veritabanına kaydet.
        // (İleride buraya "E-posta daha önce kullanılmış mı?" kontrolü ekleyeceğiz)
        // Şimdilik sadece veritabanına kaydediyoruz.
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {   // Bir kullanıcıyı ID'sine göre sil
        // Önce kullanıcının var olup olmadığını kontrol et (getUserById metodunu kullanarak)
        User existingUser = getUserById(id);
        userRepository.delete(existingUser);
    }

    public User changeUserStatus(Long id, boolean status) {     // Kullanıcının durumunu (Aktif/Pasif) değiştir.

        // Kullanıcıyı bul.
        User existingUser = getUserById(id);

        // 2. Kullanıcının aktiflik durumunu yeni gelen durumla (status) değiştir
        existingUser.setActive(status);

        // 3. Değişikliği veritabanına kaydet ve güncellenmiş kullanıcıyı geri döndür
        return userRepository.save(existingUser);
    }
}