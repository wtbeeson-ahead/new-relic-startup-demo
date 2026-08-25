package com.ahead.newrelictest.medium.config;

import com.ahead.newrelictest.medium.entity.Author;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.BookEdition;
import com.ahead.newrelictest.medium.entity.BookMetadata;
import com.ahead.newrelictest.medium.entity.BookPrice;
import com.ahead.newrelictest.medium.entity.BookReview;
import com.ahead.newrelictest.medium.entity.Category;
import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.ContractRights;
import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.CustomerAddress;
import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.entity.Discount;
import com.ahead.newrelictest.medium.entity.DiscountType;
import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.ISBN;
import com.ahead.newrelictest.medium.entity.Inventory;
import com.ahead.newrelictest.medium.entity.Language;
import com.ahead.newrelictest.medium.entity.LoyaltyTransaction;
import com.ahead.newrelictest.medium.entity.PriceType;
import com.ahead.newrelictest.medium.entity.PublicationSchedule;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.PublisherType;
import com.ahead.newrelictest.medium.entity.RightsType;
import com.ahead.newrelictest.medium.entity.RoyaltyPayment;
import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.entity.SeriesStatus;
import com.ahead.newrelictest.medium.entity.Tag;
import com.ahead.newrelictest.medium.entity.TargetAudience;
import com.ahead.newrelictest.medium.entity.TaxRate;
import com.ahead.newrelictest.medium.entity.TerritoryType;
import com.ahead.newrelictest.medium.entity.Warehouse;
import com.ahead.newrelictest.medium.entity.Wishlist;
import com.ahead.newrelictest.medium.repository.AuthorRepository;
import com.ahead.newrelictest.medium.repository.BookEditionRepository;
import com.ahead.newrelictest.medium.repository.BookMetadataRepository;
import com.ahead.newrelictest.medium.repository.BookPriceRepository;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.BookReviewRepository;
import com.ahead.newrelictest.medium.repository.CategoryRepository;
import com.ahead.newrelictest.medium.repository.ContractRepository;
import com.ahead.newrelictest.medium.repository.ContractRightsRepository;
import com.ahead.newrelictest.medium.repository.CustomerAddressRepository;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import com.ahead.newrelictest.medium.repository.DiscountRepository;
import com.ahead.newrelictest.medium.repository.ISBNRepository;
import com.ahead.newrelictest.medium.repository.InventoryRepository;
import com.ahead.newrelictest.medium.repository.LoyaltyTransactionRepository;
import com.ahead.newrelictest.medium.repository.PublicationScheduleRepository;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import com.ahead.newrelictest.medium.repository.RoyaltyPaymentRepository;
import com.ahead.newrelictest.medium.repository.SeriesRepository;
import com.ahead.newrelictest.medium.repository.TagRepository;
import com.ahead.newrelictest.medium.repository.TaxRateRepository;
import com.ahead.newrelictest.medium.repository.WarehouseRepository;
import com.ahead.newrelictest.medium.repository.WishlistRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataSeeder {

	private final AuthorRepository authorRepository;
	private final BookRepository bookRepository;
	private final WarehouseRepository warehouseRepository;
	private final InventoryRepository inventoryRepository;
	private final BookPriceRepository bookPriceRepository;
	private final DiscountRepository discountRepository;
	private final TaxRateRepository taxRateRepository;
	private final CustomerRepository customerRepository;
	private final CustomerAddressRepository customerAddressRepository;
	private final WishlistRepository wishlistRepository;
	private final BookReviewRepository bookReviewRepository;
	private final LoyaltyTransactionRepository loyaltyTransactionRepository;
	private final PublisherRepository publisherRepository;
	private final ContractRepository contractRepository;
	private final ContractRightsRepository contractRightsRepository;
	private final RoyaltyPaymentRepository royaltyPaymentRepository;
	private final ISBNRepository isbnRepository;
	private final PublicationScheduleRepository publicationScheduleRepository;
	private final CategoryRepository categoryRepository;
	private final TagRepository tagRepository;
	private final SeriesRepository seriesRepository;
	private final BookEditionRepository bookEditionRepository;
	private final BookMetadataRepository bookMetadataRepository;

	public DataSeeder(AuthorRepository authorRepository, BookRepository bookRepository,
					  WarehouseRepository warehouseRepository, InventoryRepository inventoryRepository,
					  BookPriceRepository bookPriceRepository, DiscountRepository discountRepository,
					  TaxRateRepository taxRateRepository, CustomerRepository customerRepository,
					  CustomerAddressRepository customerAddressRepository, WishlistRepository wishlistRepository,
					  BookReviewRepository bookReviewRepository, LoyaltyTransactionRepository loyaltyTransactionRepository,
					  PublisherRepository publisherRepository, ContractRepository contractRepository,
					  ContractRightsRepository contractRightsRepository, RoyaltyPaymentRepository royaltyPaymentRepository,
					  ISBNRepository isbnRepository, PublicationScheduleRepository publicationScheduleRepository,
					  CategoryRepository categoryRepository, TagRepository tagRepository,
					  SeriesRepository seriesRepository, BookEditionRepository bookEditionRepository,
					  BookMetadataRepository bookMetadataRepository) {
		this.authorRepository = authorRepository;
		this.bookRepository = bookRepository;
		this.warehouseRepository = warehouseRepository;
		this.inventoryRepository = inventoryRepository;
		this.bookPriceRepository = bookPriceRepository;
		this.discountRepository = discountRepository;
		this.taxRateRepository = taxRateRepository;
		this.customerRepository = customerRepository;
		this.customerAddressRepository = customerAddressRepository;
		this.wishlistRepository = wishlistRepository;
		this.bookReviewRepository = bookReviewRepository;
		this.loyaltyTransactionRepository = loyaltyTransactionRepository;
		this.publisherRepository = publisherRepository;
		this.contractRepository = contractRepository;
		this.contractRightsRepository = contractRightsRepository;
		this.royaltyPaymentRepository = royaltyPaymentRepository;
		this.isbnRepository = isbnRepository;
		this.publicationScheduleRepository = publicationScheduleRepository;
		this.categoryRepository = categoryRepository;
		this.tagRepository = tagRepository;
		this.seriesRepository = seriesRepository;
		this.bookEditionRepository = bookEditionRepository;
		this.bookMetadataRepository = bookMetadataRepository;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void seedData() {
		Author tolkien = new Author();
		tolkien.setName("J.R.R. Tolkien");
		tolkien.setCountry("United Kingdom");
		authorRepository.save(tolkien);

		Book hobbit = new Book();
		hobbit.setTitle("The Hobbit");
		hobbit.setPublicationYear(1937);
		hobbit.setAuthor(tolkien);
		bookRepository.save(hobbit);

		Book lotr = new Book();
		lotr.setTitle("The Lord of the Rings");
		lotr.setPublicationYear(1954);
		lotr.setAuthor(tolkien);
		bookRepository.save(lotr);

		Warehouse mainWarehouse = new Warehouse();
		mainWarehouse.setName("Main Warehouse");
		mainWarehouse.setCode("WH-001");
		mainWarehouse.setAddress("123 Main St");
		mainWarehouse.setCity("New York");
		mainWarehouse.setCountry("USA");
		mainWarehouse.setActive(true);
		warehouseRepository.save(mainWarehouse);

		Warehouse storeOne = new Warehouse();
		storeOne.setName("Store #1");
		storeOne.setCode("STORE-01");
		storeOne.setAddress("456 Market St");
		storeOne.setCity("Boston");
		storeOne.setCountry("USA");
		storeOne.setActive(true);
		warehouseRepository.save(storeOne);

		Warehouse storeTwo = new Warehouse();
		storeTwo.setName("Store #2");
		storeTwo.setCode("STORE-02");
		storeTwo.setAddress("789 Oak Ave");
		storeTwo.setCity("Chicago");
		storeTwo.setCountry("USA");
		storeTwo.setActive(true);
		warehouseRepository.save(storeTwo);

		Inventory hobbitMain = new Inventory();
		hobbitMain.setBook(hobbit);
		hobbitMain.setWarehouse(mainWarehouse);
		hobbitMain.setQuantityAvailable(150);
		hobbitMain.setQuantityReserved(10);
		hobbitMain.setReorderPoint(20);
		hobbitMain.setReorderQuantity(100);
		inventoryRepository.save(hobbitMain);

		Inventory hobbitStore1 = new Inventory();
		hobbitStore1.setBook(hobbit);
		hobbitStore1.setWarehouse(storeOne);
		hobbitStore1.setQuantityAvailable(25);
		hobbitStore1.setQuantityReserved(5);
		hobbitStore1.setReorderPoint(15);
		hobbitStore1.setReorderQuantity(50);
		inventoryRepository.save(hobbitStore1);

		Inventory lotrMain = new Inventory();
		lotrMain.setBook(lotr);
		lotrMain.setWarehouse(mainWarehouse);
		lotrMain.setQuantityAvailable(200);
		lotrMain.setQuantityReserved(15);
		lotrMain.setReorderPoint(30);
		lotrMain.setReorderQuantity(150);
		inventoryRepository.save(lotrMain);

		Inventory lotrStore1 = new Inventory();
		lotrStore1.setBook(lotr);
		lotrStore1.setWarehouse(storeOne);
		lotrStore1.setQuantityAvailable(5);
		lotrStore1.setQuantityReserved(0);
		lotrStore1.setReorderPoint(10);
		lotrStore1.setReorderQuantity(50);
		inventoryRepository.save(lotrStore1);

		Inventory lotrStore2 = new Inventory();
		lotrStore2.setBook(lotr);
		lotrStore2.setWarehouse(storeTwo);
		lotrStore2.setQuantityAvailable(8);
		lotrStore2.setQuantityReserved(2);
		lotrStore2.setReorderPoint(10);
		lotrStore2.setReorderQuantity(40);
		inventoryRepository.save(lotrStore2);

		BookPrice hobbitRetail = new BookPrice();
		hobbitRetail.setBook(hobbit);
		hobbitRetail.setPriceType(PriceType.RETAIL);
		hobbitRetail.setAmount(new BigDecimal("19.99"));
		hobbitRetail.setCurrency(Currency.USD);
		hobbitRetail.setActive(true);
		bookPriceRepository.save(hobbitRetail);

		BookPrice hobbitWholesale = new BookPrice();
		hobbitWholesale.setBook(hobbit);
		hobbitWholesale.setPriceType(PriceType.WHOLESALE);
		hobbitWholesale.setAmount(new BigDecimal("12.99"));
		hobbitWholesale.setCurrency(Currency.USD);
		hobbitWholesale.setActive(true);
		bookPriceRepository.save(hobbitWholesale);

		BookPrice hobbitPromo = new BookPrice();
		hobbitPromo.setBook(hobbit);
		hobbitPromo.setPriceType(PriceType.PROMOTIONAL);
		hobbitPromo.setAmount(new BigDecimal("14.99"));
		hobbitPromo.setCurrency(Currency.USD);
		hobbitPromo.setActive(true);
		bookPriceRepository.save(hobbitPromo);

		BookPrice lotrRetail = new BookPrice();
		lotrRetail.setBook(lotr);
		lotrRetail.setPriceType(PriceType.RETAIL);
		lotrRetail.setAmount(new BigDecimal("29.99"));
		lotrRetail.setCurrency(Currency.USD);
		lotrRetail.setActive(true);
		bookPriceRepository.save(lotrRetail);

		BookPrice lotrWholesale = new BookPrice();
		lotrWholesale.setBook(lotr);
		lotrWholesale.setPriceType(PriceType.WHOLESALE);
		lotrWholesale.setAmount(new BigDecimal("19.99"));
		lotrWholesale.setCurrency(Currency.USD);
		lotrWholesale.setActive(true);
		bookPriceRepository.save(lotrWholesale);

		BookPrice lotrMember = new BookPrice();
		lotrMember.setBook(lotr);
		lotrMember.setPriceType(PriceType.MEMBER);
		lotrMember.setAmount(new BigDecimal("24.99"));
		lotrMember.setCurrency(Currency.USD);
		lotrMember.setActive(true);
		bookPriceRepository.save(lotrMember);

		Discount percentageDiscount = new Discount();
		percentageDiscount.setCode("SAVE20");
		percentageDiscount.setName("20% Off");
		percentageDiscount.setDiscountType(DiscountType.PERCENTAGE);
		percentageDiscount.setValue(new BigDecimal("20"));
		percentageDiscount.setMinPurchaseAmount(new BigDecimal("50.00"));
		percentageDiscount.setValidFrom(LocalDateTime.now().minusDays(7));
		percentageDiscount.setValidTo(LocalDateTime.now().plusDays(30));
		percentageDiscount.setUsageLimit(100);
		percentageDiscount.setActive(true);
		discountRepository.save(percentageDiscount);

		Discount fixedDiscount = new Discount();
		fixedDiscount.setCode("FLAT5");
		fixedDiscount.setName("$5 Off");
		fixedDiscount.setDiscountType(DiscountType.FIXED_AMOUNT);
		fixedDiscount.setValue(new BigDecimal("5.00"));
		fixedDiscount.setMinPurchaseAmount(new BigDecimal("25.00"));
		fixedDiscount.setValidFrom(LocalDateTime.now().minusDays(1));
		fixedDiscount.setValidTo(LocalDateTime.now().plusDays(60));
		fixedDiscount.setActive(true);
		discountRepository.save(fixedDiscount);

		Discount bookSpecificDiscount = new Discount();
		bookSpecificDiscount.setCode("TOLKIEN15");
		bookSpecificDiscount.setName("15% Off Tolkien Books");
		bookSpecificDiscount.setDiscountType(DiscountType.PERCENTAGE);
		bookSpecificDiscount.setValue(new BigDecimal("15"));
		bookSpecificDiscount.setValidFrom(LocalDateTime.now().minusDays(3));
		bookSpecificDiscount.setValidTo(LocalDateTime.now().plusDays(90));
		bookSpecificDiscount.setActive(true);
		bookSpecificDiscount = discountRepository.save(bookSpecificDiscount);
		bookSpecificDiscount.getApplicableBooks().add(hobbit);
		bookSpecificDiscount.getApplicableBooks().add(lotr);
		discountRepository.save(bookSpecificDiscount);

		TaxRate usSalesTax = new TaxRate();
		usSalesTax.setCountry("USA");
		usSalesTax.setStateProvince("NY");
		usSalesTax.setTaxType("Sales Tax");
		usSalesTax.setRate(new BigDecimal("0.0875"));
		usSalesTax.setActive(true);
		taxRateRepository.save(usSalesTax);

		TaxRate caSalesTax = new TaxRate();
		caSalesTax.setCountry("USA");
		caSalesTax.setStateProvince("CA");
		caSalesTax.setTaxType("Sales Tax");
		caSalesTax.setRate(new BigDecimal("0.0725"));
		caSalesTax.setActive(true);
		taxRateRepository.save(caSalesTax);

		TaxRate ilSalesTax = new TaxRate();
		ilSalesTax.setCountry("USA");
		ilSalesTax.setStateProvince("IL");
		ilSalesTax.setTaxType("Sales Tax");
		ilSalesTax.setRate(new BigDecimal("0.0625"));
		ilSalesTax.setActive(true);
		taxRateRepository.save(ilSalesTax);

		TaxRate ukVat = new TaxRate();
		ukVat.setCountry("UK");
		ukVat.setTaxType("VAT");
		ukVat.setRate(new BigDecimal("0.2000"));
		ukVat.setActive(true);
		taxRateRepository.save(ukVat);

		TaxRate euVat = new TaxRate();
		euVat.setCountry("Germany");
		euVat.setTaxType("VAT");
		euVat.setRate(new BigDecimal("0.1900"));
		euVat.setActive(true);
		taxRateRepository.save(euVat);

		Customer customer1 = new Customer();
		customer1.setFirstName("John");
		customer1.setLastName("Doe");
		customer1.setEmail("john.doe@example.com");
		customer1.setPhone("+1-555-0101");
		customer1.setPreferredCurrency(Currency.USD);
		customer1.setStatus(CustomerStatus.ACTIVE);
		customer1 = customerRepository.save(customer1);

		CustomerAddress address1 = new CustomerAddress();
		address1.setCustomer(customer1);
		address1.setAddressType("BOTH");
		address1.setStreet1("123 Main Street");
		address1.setCity("New York");
		address1.setState("NY");
		address1.setPostalCode("10001");
		address1.setCountry("United States");
		address1.setIsDefault(true);
		customerAddressRepository.save(address1);

		Customer customer2 = new Customer();
		customer2.setFirstName("Jane");
		customer2.setLastName("Smith");
		customer2.setEmail("jane.smith@example.com");
		customer2.setPhone("+1-555-0102");
		customer2.setPreferredCurrency(Currency.USD);
		customer2.setStatus(CustomerStatus.ACTIVE);
		customer2 = customerRepository.save(customer2);

		CustomerAddress address2 = new CustomerAddress();
		address2.setCustomer(customer2);
		address2.setAddressType("SHIPPING");
		address2.setStreet1("456 Oak Avenue");
		address2.setCity("Los Angeles");
		address2.setState("CA");
		address2.setPostalCode("90001");
		address2.setCountry("United States");
		address2.setIsDefault(true);
		customerAddressRepository.save(address2);

		Customer customer3 = new Customer();
		customer3.setFirstName("Robert");
		customer3.setLastName("Johnson");
		customer3.setEmail("robert.johnson@example.com");
		customer3.setPhone("+44-20-7946-0958");
		customer3.setPreferredCurrency(Currency.GBP);
		customer3.setStatus(CustomerStatus.ACTIVE);
		customer3 = customerRepository.save(customer3);

		CustomerAddress address3 = new CustomerAddress();
		address3.setCustomer(customer3);
		address3.setAddressType("BOTH");
		address3.setStreet1("10 Downing Street");
		address3.setCity("London");
		address3.setPostalCode("SW1A 2AA");
		address3.setCountry("United Kingdom");
		address3.setIsDefault(true);
		customerAddressRepository.save(address3);

		Wishlist wishlist1 = new Wishlist();
		wishlist1.setCustomer(customer1);
		wishlist1.setBook(lotr);
		wishlist1.setPriority(5);
		wishlist1.setNotes("Want to read this classic");
		wishlistRepository.save(wishlist1);

		Wishlist wishlist2 = new Wishlist();
		wishlist2.setCustomer(customer2);
		wishlist2.setBook(hobbit);
		wishlist2.setPriority(4);
		wishlist2.setNotes("Gift for my nephew");
		wishlistRepository.save(wishlist2);

		BookReview review1 = new BookReview();
		review1.setCustomer(customer1);
		review1.setBook(hobbit);
		review1.setRating(5);
		review1.setTitle("A timeless classic!");
		review1.setReviewText("The Hobbit is an amazing adventure story that captivates readers of all ages.");
		review1.setVerified(false);
		bookReviewRepository.save(review1);

		BookReview review2 = new BookReview();
		review2.setCustomer(customer2);
		review2.setBook(hobbit);
		review2.setRating(4);
		review2.setTitle("Great read");
		review2.setReviewText("Enjoyed this book immensely. Perfect for fantasy lovers.");
		review2.setVerified(false);
		bookReviewRepository.save(review2);

		BookReview review3 = new BookReview();
		review3.setCustomer(customer3);
		review3.setBook(lotr);
		review3.setRating(5);
		review3.setTitle("Epic masterpiece");
		review3.setReviewText("The Fellowship of the Ring is the beginning of an epic journey. Highly recommended!");
		review3.setVerified(false);
		bookReviewRepository.save(review3);

		LoyaltyTransaction loyaltyTx1 = new LoyaltyTransaction();
		loyaltyTx1.setCustomer(customer1);
		loyaltyTx1.setTransactionType("EARNED");
		loyaltyTx1.setPoints(100);
		loyaltyTx1.setDescription("Welcome bonus");
		loyaltyTx1.setExpirationDate(java.time.LocalDate.now().plusYears(1));
		loyaltyTransactionRepository.save(loyaltyTx1);

		customer1.setLoyaltyPoints(100);
		customerRepository.save(customer1);

		LoyaltyTransaction loyaltyTx2 = new LoyaltyTransaction();
		loyaltyTx2.setCustomer(customer2);
		loyaltyTx2.setTransactionType("EARNED");
		loyaltyTx2.setPoints(50);
		loyaltyTx2.setDescription("Welcome bonus");
		loyaltyTx2.setExpirationDate(java.time.LocalDate.now().plusYears(1));
		loyaltyTransactionRepository.save(loyaltyTx2);

		customer2.setLoyaltyPoints(50);
		customerRepository.save(customer2);

		Publisher harpercollins = new Publisher();
		harpercollins.setName("HarperCollins");
		harpercollins.setLegalName("HarperCollins Publishers LLC");
		harpercollins.setType(PublisherType.TRADITIONAL);
		harpercollins.setFoundedYear(1989);
		harpercollins.setCountry("United States");
		harpercollins.setWebsite("https://www.harpercollins.com");
		harpercollins.setEmail("info@harpercollins.com");
		harpercollins.setPhone("+1-212-207-7000");
		harpercollins.setAddress("195 Broadway");
		harpercollins.setCity("New York");
		harpercollins.setState("NY");
		harpercollins.setPostalCode("10007");
		harpercollins = publisherRepository.save(harpercollins);

		Publisher allenunwin = new Publisher();
		allenunwin.setName("Allen & Unwin");
		allenunwin.setLegalName("Allen & Unwin Pty Ltd");
		allenunwin.setType(PublisherType.INDEPENDENT);
		allenunwin.setFoundedYear(1914);
		allenunwin.setCountry("United Kingdom");
		allenunwin.setWebsite("https://www.allenandunwin.com");
		allenunwin.setEmail("info@allenandunwin.com");
		allenunwin.setAddress("83 Alexander Street");
		allenunwin.setCity("London");
		allenunwin = publisherRepository.save(allenunwin);

		Publisher houghton = new Publisher();
		houghton.setName("Houghton Mifflin");
		houghton.setLegalName("Houghton Mifflin Harcourt Publishing Company");
		houghton.setType(PublisherType.TRADITIONAL);
		houghton.setFoundedYear(1832);
		houghton.setCountry("United States");
		houghton.setWebsite("https://www.hmhco.com");
		houghton.setEmail("info@hmhco.com");
		houghton.setAddress("125 High Street");
		houghton.setCity("Boston");
		houghton.setState("MA");
		houghton.setPostalCode("02110");
		houghton = publisherRepository.save(houghton);

		hobbit.getPublishers().add(allenunwin);
		hobbit.getPublishers().add(houghton);
		bookRepository.save(hobbit);

		lotr.getPublishers().add(allenunwin);
		lotr.getPublishers().add(harpercollins);
		bookRepository.save(lotr);

		Contract hobbitContract1 = new Contract();
		hobbitContract1.setPublisher(allenunwin);
		hobbitContract1.setBook(hobbit);
		hobbitContract1.setStartDate(LocalDate.of(1937, 9, 21));
		hobbitContract1.setRoyaltyPercentage(new BigDecimal("10.00"));
		hobbitContract1.setAdvanceAmount(new BigDecimal("5000.00"));
		hobbitContract1.setAdvancePaid(new BigDecimal("5000.00"));
		hobbitContract1.setTerritory(TerritoryType.WORLDWIDE);
		hobbitContract1.setExclusiveRights(true);
		hobbitContract1 = contractRepository.save(hobbitContract1);

		ContractRights hobbitPrint = new ContractRights();
		hobbitPrint.setContract(hobbitContract1);
		hobbitPrint.setRightsType(RightsType.PRINT);
		hobbitPrint.setGranted(true);
		hobbitPrint.setStartDate(LocalDate.of(1937, 9, 21));
		contractRightsRepository.save(hobbitPrint);

		ContractRights hobbitDigital = new ContractRights();
		hobbitDigital.setContract(hobbitContract1);
		hobbitDigital.setRightsType(RightsType.DIGITAL);
		hobbitDigital.setGranted(true);
		hobbitDigital.setStartDate(LocalDate.of(2000, 1, 1));
		contractRightsRepository.save(hobbitDigital);

		Contract lotrContract1 = new Contract();
		lotrContract1.setPublisher(allenunwin);
		lotrContract1.setBook(lotr);
		lotrContract1.setStartDate(LocalDate.of(1954, 7, 29));
		lotrContract1.setRoyaltyPercentage(new BigDecimal("12.50"));
		lotrContract1.setAdvanceAmount(new BigDecimal("10000.00"));
		lotrContract1.setAdvancePaid(new BigDecimal("10000.00"));
		lotrContract1.setTerritory(TerritoryType.EUROPE);
		lotrContract1.setExclusiveRights(true);
		lotrContract1 = contractRepository.save(lotrContract1);

		ContractRights lotrAllRights = new ContractRights();
		lotrAllRights.setContract(lotrContract1);
		lotrAllRights.setRightsType(RightsType.ALL_RIGHTS);
		lotrAllRights.setGranted(true);
		lotrAllRights.setStartDate(LocalDate.of(1954, 7, 29));
		contractRightsRepository.save(lotrAllRights);

		RoyaltyPayment hobbitRoyalty1 = new RoyaltyPayment();
		hobbitRoyalty1.setContract(hobbitContract1);
		hobbitRoyalty1.setPaymentDate(LocalDate.of(2023, 12, 31));
		hobbitRoyalty1.setPeriodStart(LocalDate.of(2023, 7, 1));
		hobbitRoyalty1.setPeriodEnd(LocalDate.of(2023, 12, 31));
		hobbitRoyalty1.setUnitsSold(5000);
		hobbitRoyalty1.setGrossRevenue(new BigDecimal("99950.00"));
		hobbitRoyalty1.setRoyaltyRate(new BigDecimal("10.00"));
		hobbitRoyalty1.setRoyaltyAmount(new BigDecimal("9995.00"));
		hobbitRoyalty1.setAdvanceDeduction(BigDecimal.ZERO);
		hobbitRoyalty1.setNetPayment(new BigDecimal("9995.00"));
		hobbitRoyalty1.setCurrency(Currency.USD);
		royaltyPaymentRepository.save(hobbitRoyalty1);

		ISBN hobbitHardcover = new ISBN();
		hobbitHardcover.setIsbn("978-0-618-00221-3");
		hobbitHardcover.setBook(hobbit);
		hobbitHardcover.setPublisher(allenunwin);
		hobbitHardcover.setFormat("Hardcover");
		hobbitHardcover.setRegistrationDate(LocalDate.of(1937, 9, 21));
		hobbitHardcover.setActive(true);
		isbnRepository.save(hobbitHardcover);

		ISBN hobbitPaperback = new ISBN();
		hobbitPaperback.setIsbn("978-0-547-92822-7");
		hobbitPaperback.setBook(hobbit);
		hobbitPaperback.setPublisher(houghton);
		hobbitPaperback.setFormat("Paperback");
		hobbitPaperback.setRegistrationDate(LocalDate.of(1999, 9, 15));
		hobbitPaperback.setActive(true);
		isbnRepository.save(hobbitPaperback);

		ISBN lotrHardcover = new ISBN();
		lotrHardcover.setIsbn("978-0-618-00222-0");
		lotrHardcover.setBook(lotr);
		lotrHardcover.setPublisher(allenunwin);
		lotrHardcover.setFormat("Hardcover");
		lotrHardcover.setRegistrationDate(LocalDate.of(1954, 7, 29));
		lotrHardcover.setActive(true);
		isbnRepository.save(lotrHardcover);

		ISBN lotrPaperback = new ISBN();
		lotrPaperback.setIsbn("978-0-544-00341-5");
		lotrPaperback.setBook(lotr);
		lotrPaperback.setPublisher(harpercollins);
		lotrPaperback.setFormat("Paperback");
		lotrPaperback.setRegistrationDate(LocalDate.of(2012, 9, 18));
		lotrPaperback.setActive(true);
		isbnRepository.save(lotrPaperback);

		PublicationSchedule hobbitReprint = new PublicationSchedule();
		hobbitReprint.setBook(hobbit);
		hobbitReprint.setPublisher(houghton);
		hobbitReprint.setPlannedPublicationDate(LocalDate.now().plusMonths(3));
		hobbitReprint.setFormat("Special Edition Hardcover");
		hobbitReprint.setPrintRun(10000);
		hobbitReprint.setTerritory(TerritoryType.NORTH_AMERICA);
		hobbitReprint.setStatus("PLANNED");
		publicationScheduleRepository.save(hobbitReprint);

		PublicationSchedule lotrAnniversary = new PublicationSchedule();
		lotrAnniversary.setBook(lotr);
		lotrAnniversary.setPublisher(harpercollins);
		lotrAnniversary.setPlannedPublicationDate(LocalDate.now().plusMonths(6));
		lotrAnniversary.setFormat("70th Anniversary Edition");
		lotrAnniversary.setPrintRun(25000);
		lotrAnniversary.setTerritory(TerritoryType.WORLDWIDE);
		lotrAnniversary.setStatus("IN_PRODUCTION");
		publicationScheduleRepository.save(lotrAnniversary);

		Category fiction = new Category();
		fiction.setName("Fiction");
		fiction.setDescription("Fictional works");
		fiction.setSlug("fiction");
		fiction.setDisplayOrder(1);
		categoryRepository.save(fiction);

		Category fantasy = new Category();
		fantasy.setName("Fantasy");
		fantasy.setDescription("Fantasy and magical realism");
		fantasy.setSlug("fantasy");
		fantasy.setDisplayOrder(1);
		fantasy.setParentCategory(fiction);
		categoryRepository.save(fantasy);

		Category epicFantasy = new Category();
		epicFantasy.setName("Epic Fantasy");
		epicFantasy.setDescription("Grand-scale fantasy adventures");
		epicFantasy.setSlug("epic-fantasy");
		epicFantasy.setDisplayOrder(1);
		epicFantasy.setParentCategory(fantasy);
		categoryRepository.save(epicFantasy);

		Category sciFi = new Category();
		sciFi.setName("Science Fiction");
		sciFi.setDescription("Science fiction and speculative fiction");
		sciFi.setSlug("science-fiction");
		sciFi.setDisplayOrder(2);
		sciFi.setParentCategory(fiction);
		categoryRepository.save(sciFi);

		Category mystery = new Category();
		mystery.setName("Mystery");
		mystery.setDescription("Mystery and detective fiction");
		mystery.setSlug("mystery");
		mystery.setDisplayOrder(3);
		mystery.setParentCategory(fiction);
		categoryRepository.save(mystery);

		Category nonFiction = new Category();
		nonFiction.setName("Non-Fiction");
		nonFiction.setDescription("Non-fictional works");
		nonFiction.setSlug("non-fiction");
		nonFiction.setDisplayOrder(2);
		categoryRepository.save(nonFiction);

		Category biography = new Category();
		biography.setName("Biography");
		biography.setDescription("Biographies and memoirs");
		biography.setSlug("biography");
		biography.setDisplayOrder(1);
		biography.setParentCategory(nonFiction);
		categoryRepository.save(biography);

		Tag bestseller = new Tag();
		bestseller.setName("Bestseller");
		bestseller.setDescription("Best-selling books");
		bestseller.setSlug("bestseller");
		tagRepository.save(bestseller);

		Tag classic = new Tag();
		classic.setName("Classic");
		classic.setDescription("Classic literature");
		classic.setSlug("classic");
		tagRepository.save(classic);

		Tag awardWinning = new Tag();
		awardWinning.setName("Award Winning");
		awardWinning.setDescription("Award-winning books");
		awardWinning.setSlug("award-winning");
		tagRepository.save(awardWinning);

		Tag mustRead = new Tag();
		mustRead.setName("Must Read");
		mustRead.setDescription("Essential reading");
		mustRead.setSlug("must-read");
		tagRepository.save(mustRead);

		Tag adventure = new Tag();
		adventure.setName("Adventure");
		adventure.setDescription("Adventure stories");
		adventure.setSlug("adventure");
		tagRepository.save(adventure);

		Series lotrSeries = new Series();
		lotrSeries.setName("The Lord of the Rings");
		lotrSeries.setDescription("The epic fantasy trilogy by J.R.R. Tolkien");
		lotrSeries.setTotalVolumes(3);
		lotrSeries.setStatus(SeriesStatus.COMPLETED);
		seriesRepository.save(lotrSeries);

		Series middleEarthSeries = new Series();
		middleEarthSeries.setName("Middle-earth Legendarium");
		middleEarthSeries.setDescription("The complete collection of Middle-earth stories");
		middleEarthSeries.setTotalVolumes(5);
		middleEarthSeries.setStatus(SeriesStatus.COMPLETED);
		seriesRepository.save(middleEarthSeries);

		BookEdition hobbitHardcoverEdition = new BookEdition();
		hobbitHardcoverEdition.setBook(hobbit);
		hobbitHardcoverEdition.setEditionType(EditionType.HARDCOVER);
		hobbitHardcoverEdition.setIsbn13("978-0-618-00221-3");
		hobbitHardcoverEdition.setIsbn10("0-618-00221-9");
		hobbitHardcoverEdition.setPageCount(310);
		hobbitHardcoverEdition.setLanguage(Language.ENGLISH);
		hobbitHardcoverEdition.setDimensions("8.5 x 5.5 x 1.2 inches");
		hobbitHardcoverEdition.setWeight(new BigDecimal("1.2"));
		hobbitHardcoverEdition.setPublishedDate(LocalDate.of(1937, 9, 21));
		hobbitHardcoverEdition.setCoverImageUrl("https://example.com/covers/hobbit-hardcover.jpg");
		hobbitHardcoverEdition.setSeries(middleEarthSeries);
		hobbitHardcoverEdition.setVolumeNumber(1);
		bookEditionRepository.save(hobbitHardcoverEdition);

		BookEdition hobbitPaperbackEdition = new BookEdition();
		hobbitPaperbackEdition.setBook(hobbit);
		hobbitPaperbackEdition.setEditionType(EditionType.PAPERBACK);
		hobbitPaperbackEdition.setIsbn13("978-0-547-92822-7");
		hobbitPaperbackEdition.setIsbn10("0-547-92822-4");
		hobbitPaperbackEdition.setPageCount(300);
		hobbitPaperbackEdition.setLanguage(Language.ENGLISH);
		hobbitPaperbackEdition.setDimensions("7.5 x 4.5 x 0.8 inches");
		hobbitPaperbackEdition.setWeight(new BigDecimal("0.6"));
		hobbitPaperbackEdition.setPublishedDate(LocalDate.of(2012, 9, 18));
		hobbitPaperbackEdition.setCoverImageUrl("https://example.com/covers/hobbit-paperback.jpg");
		hobbitPaperbackEdition.setSeries(middleEarthSeries);
		hobbitPaperbackEdition.setVolumeNumber(1);
		bookEditionRepository.save(hobbitPaperbackEdition);

		BookEdition hobbitEbookEdition = new BookEdition();
		hobbitEbookEdition.setBook(hobbit);
		hobbitEbookEdition.setEditionType(EditionType.EBOOK);
		hobbitEbookEdition.setIsbn13("978-0-547-95155-3");
		hobbitEbookEdition.setLanguage(Language.ENGLISH);
		hobbitEbookEdition.setPublishedDate(LocalDate.of(2012, 9, 18));
		hobbitEbookEdition.setCoverImageUrl("https://example.com/covers/hobbit-ebook.jpg");
		hobbitEbookEdition.setSeries(middleEarthSeries);
		hobbitEbookEdition.setVolumeNumber(1);
		bookEditionRepository.save(hobbitEbookEdition);

		BookEdition lotrHardcoverEdition = new BookEdition();
		lotrHardcoverEdition.setBook(lotr);
		lotrHardcoverEdition.setEditionType(EditionType.HARDCOVER);
		lotrHardcoverEdition.setIsbn13("978-0-618-64561-1");
		lotrHardcoverEdition.setIsbn10("0-618-64561-5");
		lotrHardcoverEdition.setPageCount(1178);
		lotrHardcoverEdition.setLanguage(Language.ENGLISH);
		lotrHardcoverEdition.setDimensions("9 x 6 x 2.5 inches");
		lotrHardcoverEdition.setWeight(new BigDecimal("2.8"));
		lotrHardcoverEdition.setPublishedDate(LocalDate.of(1954, 7, 29));
		lotrHardcoverEdition.setCoverImageUrl("https://example.com/covers/lotr-hardcover.jpg");
		lotrHardcoverEdition.setSeries(lotrSeries);
		lotrHardcoverEdition.setVolumeNumber(1);
		bookEditionRepository.save(lotrHardcoverEdition);

		BookEdition lotrPaperbackEdition = new BookEdition();
		lotrPaperbackEdition.setBook(lotr);
		lotrPaperbackEdition.setEditionType(EditionType.PAPERBACK);
		lotrPaperbackEdition.setIsbn13("978-0-544-00341-5");
		lotrPaperbackEdition.setIsbn10("0-544-00341-9");
		lotrPaperbackEdition.setPageCount(1216);
		lotrPaperbackEdition.setLanguage(Language.ENGLISH);
		lotrPaperbackEdition.setDimensions("8 x 5.2 x 1.8 inches");
		lotrPaperbackEdition.setWeight(new BigDecimal("1.5"));
		lotrPaperbackEdition.setPublishedDate(LocalDate.of(2012, 8, 14));
		lotrPaperbackEdition.setCoverImageUrl("https://example.com/covers/lotr-paperback.jpg");
		lotrPaperbackEdition.setSeries(lotrSeries);
		lotrPaperbackEdition.setVolumeNumber(1);
		bookEditionRepository.save(lotrPaperbackEdition);

		BookMetadata hobbitMetadata = new BookMetadata();
		hobbitMetadata.setBook(hobbit);
		hobbitMetadata.setShortDescription("A fantasy adventure about a hobbit's unexpected journey.");
		hobbitMetadata.setLongDescription("Bilbo Baggins is a hobbit who enjoys a comfortable, unambitious life, rarely traveling any farther than his pantry or cellar. But his contentment is disturbed when the wizard Gandalf and a company of dwarves arrive on his doorstep one day to whisk him away on an adventure. They have launched a plot to raid the treasure hoard guarded by Smaug the Magnificent, a large and very dangerous dragon. Bilbo reluctantly joins their quest, unaware that on his journey to the Lonely Mountain he will encounter both a magic ring and a frightening creature known as Gollum.");
		hobbitMetadata.setExcerpt("In a hole in the ground there lived a hobbit. Not a nasty, dirty, wet hole, filled with the ends of worms and an oozy smell, nor yet a dry, bare, sandy hole with nothing in it to sit down on or to eat: it was a hobbit-hole, and that means comfort.");
		hobbitMetadata.setCoverImageUrl("https://example.com/covers/hobbit-main.jpg");
		hobbitMetadata.setBackCoverText("A great modern classic and the prelude to The Lord of the Rings.");
		hobbitMetadata.setTargetAudience(TargetAudience.ALL_AGES);
		hobbitMetadata.setReadingLevel("Ages 10+");
		hobbit.setMetadata(hobbitMetadata);

		BookMetadata lotrMetadata = new BookMetadata();
		lotrMetadata.setBook(lotr);
		lotrMetadata.setShortDescription("The epic tale of the War of the Ring and the quest to destroy the One Ring.");
		lotrMetadata.setLongDescription("One Ring to rule them all, One Ring to find them, One Ring to bring them all and in the darkness bind them. In ancient times the Rings of Power were crafted by the Elven-smiths, and Sauron, the Dark Lord, forged the One Ring, filling it with his own power so that he could rule all others. But the One Ring was taken from him, and though he sought it throughout Middle-earth, it remained lost to him. After many ages it fell into the hands of Bilbo Baggins, as told in The Hobbit. In a sleepy village in the Shire, young Frodo Baggins finds himself faced with an immense task, as his elderly cousin Bilbo entrusts the Ring to his care. Frodo must leave his home and make a perilous journey across Middle-earth to the Cracks of Doom, there to destroy the Ring and foil the Dark Lord in his evil purpose.");
		lotrMetadata.setExcerpt("When Mr. Bilbo Baggins of Bag End announced that he would shortly be celebrating his eleventy-first birthday with a party of special magnificence, there was much talk and excitement in Hobbiton.");
		lotrMetadata.setCoverImageUrl("https://example.com/covers/lotr-main.jpg");
		lotrMetadata.setBackCoverText("The greatest fantasy epic of our time.");
		lotrMetadata.setTargetAudience(TargetAudience.ADULT);
		lotrMetadata.setReadingLevel("Ages 12+");
		lotr.setMetadata(lotrMetadata);

		hobbit.getCategories().add(fiction);
		hobbit.getCategories().add(fantasy);
		hobbit.getCategories().add(epicFantasy);
		hobbit.getTags().add(classic);
		hobbit.getTags().add(bestseller);
		hobbit.getTags().add(adventure);
		hobbit.getTags().add(mustRead);
		bookRepository.save(hobbit);

		lotr.getCategories().add(fiction);
		lotr.getCategories().add(fantasy);
		lotr.getCategories().add(epicFantasy);
		lotr.getTags().add(classic);
		lotr.getTags().add(bestseller);
		lotr.getTags().add(awardWinning);
		lotr.getTags().add(adventure);
		lotr.getTags().add(mustRead);
		bookRepository.save(lotr);

		classic.setUsageCount(2);
		bestseller.setUsageCount(2);
		adventure.setUsageCount(2);
		mustRead.setUsageCount(2);
		awardWinning.setUsageCount(1);
		tagRepository.save(classic);
		tagRepository.save(bestseller);
		tagRepository.save(adventure);
		tagRepository.save(mustRead);
		tagRepository.save(awardWinning);
	}

}
