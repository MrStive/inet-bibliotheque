package inet.bibliotheque.config;

import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.DemoSpringRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.BookSpringRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.JpaBookRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.JpaDemoRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.JpaLoanRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.LoanSpringRepository;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.BookJpaMapper;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.DemoJpaMapper;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.LoanJpaMapper;
import inet.bibliotheque.application.inbound.usecase.BorrowBookUseCase;
import inet.bibliotheque.application.inbound.usecase.CreateBookUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllBookUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetBookLoanHistoryUseCase;
import inet.bibliotheque.application.inbound.usecase.ReturnLoanUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteBookByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateBookUseCase;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.GetDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateDemoUseCase;
import inet.bibliotheque.domain.demo.DemoRepository;
import inet.bibliotheque.domain.loans.LoanRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BibliothequeBeans {

    @Bean
    public BookRepository bookRepository(
            BookSpringRepository bookSpringRepository, BookJpaMapper bookJpaMapper) {
        return new JpaBookRepository(bookSpringRepository, bookJpaMapper);
    }

    @Bean
    public LoanRepository loanRepository(
            LoanSpringRepository loanSpringRepository, LoanJpaMapper loanJpaMapper) {
        return new JpaLoanRepository(loanSpringRepository, loanJpaMapper);
    }

    @Bean
    public DemoRepository demoRepository(
            DemoSpringRepository demoSpringRepository, DemoJpaMapper demoJpaMapper) {
        return new JpaDemoRepository(demoSpringRepository, demoJpaMapper);
    }

    @Bean
    public CreateDemoUseCase createDemoUseCase(DemoRepository demoRepository) {
        return new CreateDemoUseCase(demoRepository);
    }

    @Bean
    public CreateBookUseCase createBookUseCase(BookRepository bookRepository) {
        return new CreateBookUseCase(bookRepository);
    }

    @Bean
    public GetAllBookUseCase getAllBookUseCase(BookRepository bookRepository) {
        return new GetAllBookUseCase(bookRepository);
    }

    @Bean
    public GetBookByIdUseCase getBookByIdUseCase(BookRepository bookRepository) {
        return new GetBookByIdUseCase(bookRepository);
    }

    @Bean
    public GetBookLoanHistoryUseCase getBookLoanHistoryUseCase(
            BookRepository bookRepository, LoanRepository loanRepository) {
        return new GetBookLoanHistoryUseCase(bookRepository, loanRepository);
    }

    @Bean
    public UpdateBookUseCase updateBookUseCase(BookRepository bookRepository) {
        return new UpdateBookUseCase(bookRepository);
    }

    @Bean
    public DeleteBookByIdUseCase deleteBookByIdUseCase(
            BookRepository bookRepository, LoanRepository loanRepository) {
        return new DeleteBookByIdUseCase(bookRepository, loanRepository);
    }

    @Bean
    public BorrowBookUseCase borrowBookUseCase(BookRepository bookRepository, LoanRepository loanRepository) {
        return new BorrowBookUseCase(bookRepository, loanRepository);
    }

    @Bean
    public ReturnLoanUseCase returnLoanUseCase(LoanRepository loanRepository, BookRepository bookRepository) {
        return new ReturnLoanUseCase(loanRepository, bookRepository);
    }

    @Bean
    public GetAllDemoUseCase getAllDemoUseCase(DemoRepository demoRepository) {
        return new GetAllDemoUseCase(demoRepository);
    }

    @Bean
    public GetDemoByIdUseCase getDemoByIdUseCase(DemoRepository demoRepository) {
        return new GetDemoByIdUseCase(demoRepository);
    }

    @Bean
    public UpdateDemoUseCase updateDemoUseCase(DemoRepository demoRepository) {
        return new UpdateDemoUseCase(demoRepository);
    }

    @Bean
    public DeleteDemoByIdUseCase deleteDemoByIdUseCase(DemoRepository demoRepository) {
        return new DeleteDemoByIdUseCase(demoRepository);
    }
}
