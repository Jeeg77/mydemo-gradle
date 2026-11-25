package com.example.demo.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import com.example.demo.entity.Book;
import com.example.demo.repository.BookRepository;
import com.example.demo.utils.SortingItems;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;

@Service
public class BookService {

	private final BookRepository repository;

	private final ElasticsearchClient elasticsearchClient;

	public BookService(BookRepository repository, ElasticsearchClient elasticsearchClient) {
		this.repository = repository;
		this.elasticsearchClient = elasticsearchClient;
	}

	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public List<Book> listAllBooks() {
		return SortingItems.mergeBooks(repository.findAll());
	}

	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public Set<Book> setAllBooks() {
		return SortingItems.setBooks(repository.findAll());
	}

	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public Map<Integer, Book> mapAllBooks() {
		return SortingItems.mapBooks(repository.findAll());
	}

	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public Optional<Book> findBookById(String id) {
		return repository.findById(id);
	}

	@PreAuthorize("hasRole('ADMIN')")
	public Book createBook(Book book) {
		return repository.save(book);
	}

	@PreAuthorize("hasRole('ADMIN')")
	public Book updateBook(Book book) {
		return repository.save(book);
	}

	@PreAuthorize("hasRole('ADMIN')")
	public void removeBook(String id) {
		repository.deleteById(id);
	}

	@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	public List<Book> findBooksByAuthor(String author) throws ElasticsearchException, IOException {

		SearchResponse<Book> response = elasticsearchClient
				.search(s -> s.index("books").query(q -> q.match(m -> m.field("author").query(author))), Book.class);

		List<Book> books = response.hits().hits().stream()
				.map(Hit::source)
				.collect(Collectors.toList());

		return books;
	}

}
