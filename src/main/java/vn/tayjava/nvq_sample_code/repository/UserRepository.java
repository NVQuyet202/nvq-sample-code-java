package vn.tayjava.nvq_sample_code.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.tayjava.nvq_sample_code.model.User;

@Repository
//Kế thừa JpaRepository định nghĩa đối tượng và Id là kiểu gì?
public interface UserRepository extends JpaRepository<User, Long> {
}
