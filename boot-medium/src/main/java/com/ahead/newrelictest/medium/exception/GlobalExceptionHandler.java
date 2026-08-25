package com.ahead.newrelictest.medium.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(NoSuchElementException.class)
	public ProblemDetail handleNoSuchElement(NoSuchElementException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Resource Not Found");
		return problemDetail;
	}

	@ExceptionHandler(InsufficientStockException.class)
	public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Insufficient Stock");
		return problemDetail;
	}

	@ExceptionHandler(DuplicateInventoryException.class)
	public ProblemDetail handleDuplicateInventory(DuplicateInventoryException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate Inventory");
		return problemDetail;
	}

	@ExceptionHandler(InvalidDiscountException.class)
	public ProblemDetail handleInvalidDiscount(InvalidDiscountException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid Discount");
		return problemDetail;
	}

	@ExceptionHandler(InvalidPriceException.class)
	public ProblemDetail handleInvalidPrice(InvalidPriceException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid Price");
		return problemDetail;
	}

	@ExceptionHandler(OrderNotFoundException.class)
	public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Order Not Found");
		return problemDetail;
	}

	@ExceptionHandler(InvalidOrderStatusException.class)
	public ProblemDetail handleInvalidOrderStatus(InvalidOrderStatusException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid Order Status");
		return problemDetail;
	}

	@ExceptionHandler(CustomerNotFoundException.class)
	public ProblemDetail handleCustomerNotFound(CustomerNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Customer Not Found");
		return problemDetail;
	}

	@ExceptionHandler(DuplicateCustomerException.class)
	public ProblemDetail handleDuplicateCustomer(DuplicateCustomerException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate Customer");
		return problemDetail;
	}

	@ExceptionHandler(InvalidCustomerStatusException.class)
	public ProblemDetail handleInvalidCustomerStatus(InvalidCustomerStatusException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid Customer Status");
		return problemDetail;
	}

	@ExceptionHandler(PublisherNotFoundException.class)
	public ProblemDetail handlePublisherNotFound(PublisherNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Publisher Not Found");
		return problemDetail;
	}

	@ExceptionHandler(DuplicatePublisherException.class)
	public ProblemDetail handleDuplicatePublisher(DuplicatePublisherException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate Publisher");
		return problemDetail;
	}

	@ExceptionHandler(ContractNotFoundException.class)
	public ProblemDetail handleContractNotFound(ContractNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Contract Not Found");
		return problemDetail;
	}

	@ExceptionHandler(InvalidContractException.class)
	public ProblemDetail handleInvalidContract(InvalidContractException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid Contract");
		return problemDetail;
	}

	@ExceptionHandler(DuplicateISBNException.class)
	public ProblemDetail handleDuplicateISBN(DuplicateISBNException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate ISBN");
		return problemDetail;
	}

	@ExceptionHandler(InvalidISBNException.class)
	public ProblemDetail handleInvalidISBN(InvalidISBNException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problemDetail.setTitle("Invalid ISBN");
		return problemDetail;
	}

	@ExceptionHandler(CategoryNotFoundException.class)
	public ProblemDetail handleCategoryNotFound(CategoryNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Category Not Found");
		return problemDetail;
	}

	@ExceptionHandler(DuplicateCategoryException.class)
	public ProblemDetail handleDuplicateCategory(DuplicateCategoryException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate Category");
		return problemDetail;
	}

	@ExceptionHandler(TagNotFoundException.class)
	public ProblemDetail handleTagNotFound(TagNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Tag Not Found");
		return problemDetail;
	}

	@ExceptionHandler(SeriesNotFoundException.class)
	public ProblemDetail handleSeriesNotFound(SeriesNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Series Not Found");
		return problemDetail;
	}

	@ExceptionHandler(BookEditionNotFoundException.class)
	public ProblemDetail handleBookEditionNotFound(BookEditionNotFoundException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problemDetail.setTitle("Book Edition Not Found");
		return problemDetail;
	}

	@ExceptionHandler(DuplicateEditionException.class)
	public ProblemDetail handleDuplicateEdition(DuplicateEditionException ex) {
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problemDetail.setTitle("Duplicate Edition");
		return problemDetail;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
		StringBuilder errors = new StringBuilder();
		ex.getBindingResult().getFieldErrors().forEach(error ->
				errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
		);
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, errors.toString());
		problemDetail.setTitle("Validation Error");
		return problemDetail;
	}
}
