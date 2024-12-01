package server.database;

import commons.BasicNote;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<BasicNote, Long> {}



