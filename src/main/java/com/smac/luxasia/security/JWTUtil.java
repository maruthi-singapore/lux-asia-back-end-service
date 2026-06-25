package com.smac.luxasia.security;

import com.smac.luxasia.model.Login;
import com.smac.luxasia.model.Users;
import com.smac.luxasia.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


@Component
public class JWTUtil {

    private String secretKey = "SmacJavaDeveloper";

    private long validityInMilliseconds = 1800000; // 30 min
    @Autowired
    CustomUserDetailsService customUserDetailsService;

    @Autowired
    Environment env;
    @Autowired
    UserRepository userRepository;


    @PostConstruct
    protected void init() {
        secretKey = Base64.getEncoder().encodeToString(secretKey.getBytes());
    }


    public String generateToken(String username, Login login) {
        Map<String, Object> claims = new HashMap<>();
        if (login.getRole().equalsIgnoreCase(env.getProperty("admin"))) {
            Users users = userRepository.findByEmailId(login.getEmailId());
            claims.put("countryName",users.getCountryName());
            claims.put("userName",users.getFirstName() +" " + users.getLastName());
        }
        claims.put("emailId",login.getEmailId());
        claims.put("role",login.getRole());
        return createToken(claims, username);
    }

    public String createToken(Map<String, Object> claims, String username) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);
        return Jwts.builder()//
                .setClaims(claims)//
                .setSubject(username)
                .setIssuedAt(now)//
                // .setExpiration(validity)//needs to uncommented once evrything is done
                .signWith(SignatureAlgorithm.HS256, secretKey)//
                .compact();
    }

    public String getUsername(String token) {
        return extractClaim(token, Claims::getSubject);
//        return Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token).getBody().getSubject();
    }


    public boolean validateToken(String token, UserDetails user) {
        final String userName = getUsername(token);
        //  return (user.getUsername().equalsIgnoreCase(userName)&&!isTokenExpired(token));  // needs tobe uncommented
        return (user.getUsername().equalsIgnoreCase(userName));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token).getBody();
    }
}
