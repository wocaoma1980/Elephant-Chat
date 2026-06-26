package com.dv16888.www.service;

import com.dv16888.www.entity.NoteBook;
import com.dv16888.www.entity.paging.Paged;
import com.dv16888.www.entity.paging.Paging;
import com.dv16888.www.repository.NoteBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class NoteBookService {
    @Autowired
    private NoteBookRepository noteBookRepository;

    public NoteBook createUpdate(NoteBook noteBook){
        return noteBookRepository.save(noteBook);
    }

    public Paged<NoteBook> getAllNoteBook(int pageNumber, int size){
        PageRequest pageRequest = PageRequest.of(pageNumber-1, size, Sort.by(Sort.Direction.DESC, "nbid"));
        Page<NoteBook> noteBooks = noteBookRepository.findAll(pageRequest);
        return new Paged<>(noteBooks, Paging.of(noteBooks.getTotalPages(), pageNumber, size));
    }

    public void deleteNoteBook(int id){
        NoteBook noteBook = noteBookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid Notebook Id:" + id));
        noteBookRepository.delete(noteBook);
    }

    public NoteBook getNoteBook(int id){
        return noteBookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid Notebook Id:" + id));
    }
}
