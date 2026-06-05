package com.wellsfargo.counselor.entity;

import com.wellsfargo.counselor.repository.AdvisorRepository;
import com.wellsfargo.counselor.repository.SecurityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
class DataModelMappingTest {

    @Autowired
    private AdvisorRepository advisorRepository;

    @Autowired
    private SecurityRepository securityRepository;

    @Test
    void persistsAdvisorClientPortfolioHoldingAndSecurityGraph() {
        Advisor advisor = new Advisor("WF-1001", "Avery", "Stone", "avery.stone@example.com");
        advisor.setBranch("Charlotte Wealth Office");

        Client client = new Client("Jordan", "Reed", "jordan.reed@example.com");
        client.setDateOfBirth(LocalDate.of(1988, 4, 12));
        client.setRiskTolerance("Moderate");
        client.setInvestmentObjective("Retirement income");
        client.setStatus("Active");

        Portfolio portfolio = new Portfolio("Balanced Growth", "ACCT-90001");
        portfolio.setPortfolioType("Taxable Brokerage");
        portfolio.setTargetAllocation("60% equity / 40% fixed income");
        portfolio.setOpenedDate(LocalDate.of(2024, 1, 15));
        portfolio.setStatus("Open");

        Security security = new Security("VTI", "Vanguard Total Stock Market ETF");
        security.setSecurityType("ETF");
        security.setExchange("NYSEARCA");
        security.setCurrency("USD");
        security.setCurrentPrice(new BigDecimal("250.15"));
        security.setRiskRating("Moderate");
        securityRepository.save(security);

        Holding holding = new Holding(security, new BigDecimal("25.500000"));
        holding.setAverageCost(new BigDecimal("230.1200"));
        holding.setMarketValue(new BigDecimal("6378.83"));
        holding.setAllocationPercent(new BigDecimal("32.50"));
        holding.setAcquiredDate(LocalDate.of(2024, 2, 1));

        portfolio.addHolding(holding);
        client.addPortfolio(portfolio);
        advisor.addClient(client);

        Advisor savedAdvisor = advisorRepository.saveAndFlush(advisor);

        Advisor foundAdvisor = advisorRepository.findById(savedAdvisor.getAdvisorId()).orElseThrow();
        assertThat(foundAdvisor.getClients()).hasSize(1);

        Client foundClient = foundAdvisor.getClients().getFirst();
        assertThat(foundClient.getAdvisor().getAdvisorId()).isEqualTo(foundAdvisor.getAdvisorId());
        assertThat(foundClient.getPortfolios()).hasSize(1);

        Portfolio foundPortfolio = foundClient.getPortfolios().getFirst();
        assertThat(foundPortfolio.getClient().getClientId()).isEqualTo(foundClient.getClientId());
        assertThat(foundPortfolio.getHoldings()).hasSize(1);

        Holding foundHolding = foundPortfolio.getHoldings().getFirst();
        assertThat(foundHolding.getPortfolio().getPortfolioId()).isEqualTo(foundPortfolio.getPortfolioId());
        assertThat(foundHolding.getSecurity().getTicker()).isEqualTo("VTI");
        assertThat(foundHolding.getQuantity()).isEqualByComparingTo("25.500000");
    }
}

