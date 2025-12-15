package fullstack2da.cart.security;

import org.springframework.stereotype.Component;

@Component
public class JwtVerifier {
  private java.security.Key key() {
    String secret = System.getenv("AUTH_JWT_SECRET");
    if (secret == null || secret.trim().isEmpty()) throw new RuntimeException("jwt_secret_missing");
    return io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  public io.jsonwebtoken.Claims parse(String authHeader) {
    if (authHeader == null || !authHeader.startsWith("Bearer ")) throw new RuntimeException("unauthorized");
    String token = authHeader.substring(7);
    return io.jsonwebtoken.Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody();
  }

  public String getEmail(String authHeader) {
    return parse(authHeader).getSubject();
  }
}
