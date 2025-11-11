package com.linlom.coms.config;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

  /**
   * JWT 签发密钥，务必在生产环境中替换为环境变量。
   */
  private String secret = "please-change-this-secret";

  /**
   * 默认过期时间。
   */
  private Duration expiration = Duration.ofHours(4);

  /**
   * 记住我下的过期时间。
   */
  private Duration rememberMeExpiration = Duration.ofDays(7);
}
