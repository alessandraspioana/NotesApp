package server.database;

import commons.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileEntityRepository extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findByNoteID(long noteID);
}
