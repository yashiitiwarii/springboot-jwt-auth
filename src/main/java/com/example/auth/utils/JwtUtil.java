package com.example.auth.utils;

import com.example.auth.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
@Component
public class JwtUtil {
    private static final String SECRET = "myVerySecureSecretKeyThatIsAtLeast32CharactersLongForHS256";
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));


    public String generateToken(String email, Role role){
       return Jwts.builder().setSubject(email).claim("role", role.name()).signWith(SECRET_KEY).setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)).compact();
   }

   public Claims extractAllClaims(String token){
       return Jwts.parserBuilder().setSigningKey(SECRET_KEY).build().parseClaimsJws(token).getBody();
   }

   public String extractRole(String token){
        return extractAllClaims(token).get("role").toString();
   }

   public String extractEmail(String token){
       return extractAllClaims(token).getSubject();
   }

   public Boolean validateToken(String token, String email){
       final String emailSent = extractEmail(token);
       return (emailSent.equals(email) && !isExpired(token));
   }

   public boolean isExpired(String token){
       return extractAllClaims(token).getExpiration().before(new Date());
   }
}
//a jwt has header (konse algo se sign hua hua token) , signature, payload, , payload has subject, expiry date, and iissued date
//we extract claims i.e the payloadd