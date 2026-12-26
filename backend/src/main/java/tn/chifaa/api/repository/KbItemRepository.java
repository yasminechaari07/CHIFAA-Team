package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.KbItem;

public interface KbItemRepository extends JpaRepository<KbItem, String> {
}
