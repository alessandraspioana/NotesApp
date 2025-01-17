package server.database;

import commons.BasicNote;

import commons.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<BasicNote, Long> {

    List<BasicNote> findByCollection(Collection collection);

    boolean existsById(long id);
}



