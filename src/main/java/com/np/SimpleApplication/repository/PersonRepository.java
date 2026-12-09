package com.np.SimpleApplication.repository;

import com.np.SimpleApplication.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person,Long> {
}
