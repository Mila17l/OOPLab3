package com.example.lab3.repository;

import com.example.lab3.entity.Room;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends CrudRepository<Room, Long> {
    Optional<Room> findByRoomName(String roomName);
    List<Room> findByFloor(Integer floor);
}