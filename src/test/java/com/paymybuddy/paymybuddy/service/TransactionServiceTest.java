package com.paymybuddy.paymybuddy.service;

import com.paymybuddy.paymybuddy.model.Transaction;
import com.paymybuddy.paymybuddy.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class TransactionServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @Test
    void pay_fonctionneDansLeSensDeLaRelation() {
        User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
        User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
        userService.addConnection(nina.getId(), "paula@gmail.com");

        Transaction t = transactionService.pay(nina.getId(), paula.getId(),
                "Restaurant", new BigDecimal("10.50"));

        assertNotNull(t.getId());
    }

    @Test
    void pay_refuseDansLeSensInverseSiLAutreNeVousAPasAjoute() {
        User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
        User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
        userService.addConnection(nina.getId(), "paula@gmail.com");

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.pay(paula.getId(), nina.getId(),
                        "Remboursement", new BigDecimal("5.00")));
    }

    @Test
    void pay_refuseUnMontantNulOuNegatif() {
        User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
        User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
        userService.addConnection(nina.getId(), "paula@gmail.com");

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.pay(nina.getId(), paula.getId(), "Test", BigDecimal.ZERO));
    }
    @Test
    void getSentTransactions_retourneLesTransactionsEnvoyees () {
        User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
        User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
        userService.addConnection(nina.getId(), "paula@gmail.com");
transactionService.pay(nina.getId(),paula.getId(),"Restaurant",new BigDecimal("32.50"));

        List<Transaction> resultat = transactionService.getSentTransactions("nina@gmail.com");

        assertEquals(1,resultat.size());
        assertEquals("Restaurant",resultat.getFirst().getDescription());
        assertTrue(transactionService.getSentTransactions("paula@gmail.com").isEmpty());

    }
@Test
    void getReceivedTransactions_retourneLesTransactionsRecues (){
    User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
    User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
    userService.addConnection(nina.getId(), "paula@gmail.com");
    transactionService.pay(nina.getId(),paula.getId(),"Restaurant",new BigDecimal("32.50"));

    List<Transaction> resultat = transactionService.getReceivedTransactions("paula@gmail.com");
    assertEquals(1,resultat.size());
    assertEquals("Restaurant",resultat.getFirst().getDescription());
    assertTrue(transactionService.getReceivedTransactions("nina@gmail.com").isEmpty());
}
@Test
    void getReceivedTransactions_retourneLaPlusRecenteEnPremier () {
    User nina = userService.register("Nina", "nina@gmail.com", "mdp12345");
    User paula = userService.register("Paula", "paula@gmail.com", "mdp12345");
    userService.addConnection(nina.getId(), "paula@gmail.com");
    transactionService.pay(nina.getId(),paula.getId(),"Restaurant",new BigDecimal("32.50"));
    transactionService.pay(nina.getId(),paula.getId(),"Cinéma",new BigDecimal("8.50"));

    List <Transaction> resultat = transactionService.getReceivedTransactions("paula@gmail.com");

    assertEquals(2, resultat.size());
    assertEquals("Cinéma", resultat.getFirst().getDescription());
    assertEquals("Restaurant",resultat.getLast().getDescription());

}
@Test
void getSentTransactions_refuseUnEmailInconnu() {
    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> transactionService.getSentTransactions("inconnu@gmail.com"));

    assertEquals("Utilisateur introuvable.", exception.getMessage());
}
    @Test
    void getReceivedTransactions_refuseUnEmailInconnu() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getReceivedTransactions("inconnu@gmail.com"));

        assertEquals("Utilisateur introuvable.", exception.getMessage());
    }
}
