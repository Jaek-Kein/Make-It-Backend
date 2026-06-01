package com.apexrunner.features.clubs.store;

import com.apexrunner.entities.Club;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClubRepository extends JpaRepository<Club, UUID> {
}
