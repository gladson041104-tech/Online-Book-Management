package com.example.librarymanagement;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import com.example.librarymanagement.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LibrarymanagementApplicationTests {
    static final String ADMIN = "admin@example.test";
    static final String PASSWORD = UUID.randomUUID().toString();
    static final ObjectMapper JSON = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort int port;
    @Autowired LoanRepository loans;

    @DynamicPropertySource
    static void admin(DynamicPropertyRegistry p) {
        p.add("LIBRARY_ADMIN_EMAIL", () -> ADMIN);
        p.add("LIBRARY_ADMIN_PASSWORD", () -> PASSWORD);
        p.add("spring.datasource.url", () -> "jdbc:h2:mem:integration;MODE=MySQL;DB_CLOSE_DELAY=-1");
        p.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        p.add("spring.datasource.username", () -> "sa");
        p.add("spring.datasource.password", () -> "");
    }

    JsonNode call(String method, String endpoint, String token, Object body, int expected) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api" + endpoint))
                .header("Content-Type","application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() :
                        HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
        if (token != null) req.header("Authorization","Bearer " + token);
        var response = HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), method + " " + endpoint);
        String s = response.body();
        return s.startsWith("{") || s.startsWith("[") ? JSON.readTree(s) : null;
    }

    String login(String email) throws Exception {
        return call("POST","/auth/login",null,Map.of("email",email,"password",PASSWORD),200)
                .get("token").asString();
    }

    @Test void authorizationAndPrivacy() throws Exception {
        call("GET","/books",null,null,401);
        call("GET","/dashboard","invalid",null,401);
        call("POST","/auth/login",null,Map.of("email",ADMIN,"password","incorrect"),401);
        String admin = login(ADMIN);
        String email = "privacy@example.test";
        JsonNode member = call("POST","/members",admin,
                Map.of("email",email,"name","Test reader","password",PASSWORD,"role","ROLE_ADMIN"),201);
        assertFalse(member.has("password"));
        String reader = login(email);
        call("GET","/dashboard",reader,null,403);
        call("POST","/books",reader,Map.of(),403);
        call("GET","/members",reader,null,403);
        call("GET","/loans",reader,null,403);
        assertEquals(0,call("GET","/me/loans",reader,null,200).size());
        call("GET","/books",reader,null,200);
        String path = "/members/" + member.get("id").asLong();
        call("PUT",path,admin,Map.of("name","New name","email",email),200);
        login(email);
        call("PUT",path,admin,Map.of("name","New name","email",email,"password",UUID.randomUUID().toString()),200);
        call("GET","/me/loans",reader,null,401);
        call("DELETE",path,admin,null,200);
    }

    @Test void categorySearchAndAvailability() throws Exception {
        String admin = login(ADMIN);
        long c = call("POST","/categories",admin,Map.of("name","Music"),201).get("id").asLong();
        var book = Map.of("isbn","TEST-1","title","Practice","category","Music","author","P. Key","totalCopies",2);
        long b = call("POST","/books",admin,book,201).get("id").asLong();
        call("POST","/books",admin,book,400);
        call("DELETE","/categories/"+c,admin,null,400);
        call("PUT","/categories/"+c,admin,Map.of("name","Piano"),200);
        assertEquals("Piano",call("GET","/books/"+b,admin,null,200).get("category").asString());
        assertEquals(1,call("GET","/books/search/all?keyword=piano",admin,null,200).get("content").size());
        call("GET","/books/available?size=0",admin,null,400);
        call("GET","/books/available",admin,null,200);
        call("DELETE","/books/"+b,admin,null,200);
        call("DELETE","/categories/"+c,admin,null,200);
    }

    @Test void issueReturnAndSettleOnce() throws Exception {
        String admin = login(ADMIN);
        call("PUT","/settings",admin,Map.of("loanDays",7,"dailyFine",2.5,"name","Test library"),200);
        String email = "loan@example.test";
        long m = call("POST","/members",admin,Map.of("name","Borrower","email",email,
                "password",PASSWORD),201).get("id").asLong();
        var book = Map.of("isbn","TEST-2","title","Algorithms","author","A. Reader","totalCopies",1);
        long b = call("POST","/books",admin,book,201).get("id").asLong();
        var issue = Map.of("memberId",m,"bookId",b);
        var loan = call("POST","/loans/issue",admin,issue,201);
        long id = loan.get("id").asLong();
        assertEquals(LocalDate.now().plusDays(7).toString(),loan.get("dueDate").asString());
        call("POST","/loans/issue",admin,issue,400);
        assertEquals(0,call("GET","/books/"+b,admin,null,200).get("availableCopies").asInt());
        assertEquals(1,call("GET","/me/loans",login(email),null,200).size());
        call("PUT","/settings",admin,Map.of("loanDays",30,"dailyFine",5,"name","Test library"),200);
        var existing = loans.findById(id).orElseThrow();
        existing.setIssueDate(LocalDate.now().minusDays(10));
        existing.setDueDate(LocalDate.now().minusDays(3));
        loans.saveAndFlush(existing);
        assertEquals(1,call("GET","/dashboard",admin,null,200).get("overdueBooks").asInt());
        var returned = call("PUT","/loans/return/"+id,admin,null,200);
        assertEquals(0,new BigDecimal("7.50").compareTo(returned.get("fine").decimalValue()));
        call("PUT","/loans/return/"+id,admin,null,400);
        assertEquals(1,call("GET","/books/"+b,admin,null,200).get("availableCopies").asInt());
        call("PUT","/loans/"+id+"/fine-paid",admin,null,200);
        call("PUT","/loans/"+id+"/fine-paid",admin,null,400);
        call("DELETE","/members/"+m,admin,null,409);
        call("DELETE","/books/"+b,admin,null,409);
    }
}
