package devPilot.backend.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.Executor;

import javax.sql.DataSource;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;

@Configuration 
@EnableAsync 
public class AppConfig {
  @Bean 
  RestClient.Builder restClientBuilder(){
    return RestClient.builder();
  }

  @Bean
  static BeanPostProcessor repoColumnFix() {
    return new BeanPostProcessor() {
      @Override
      public Object postProcessAfterInitialization(Object bean, String beanName) {
        if ("dataSource".equals(beanName) && bean instanceof DataSource dataSource) {
          try (Connection conn = dataSource.getConnection();
              Statement st = conn.createStatement()) {
            st.execute("""
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1 FROM information_schema.columns
                        WHERE table_name = 'repositories' AND column_name = 'gethub_repo_id'
                    ) AND NOT EXISTS (
                        SELECT 1 FROM information_schema.columns
                        WHERE table_name = 'repositories' AND column_name = 'github_repo_id'
                    ) THEN
                        ALTER TABLE repositories RENAME COLUMN gethub_repo_id TO github_repo_id;
                    END IF;
                END $$;
                """);
          } catch (SQLException ignored) {
          }
        }
        return bean;
      }
    };
  }

  @Bean (name = "indexingExecutor")
  Executor indexingExecutor(){
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(4);
    executor.setQueueCapacity(50);
    executor.setThreadNamePrefix("index-");
    executor.initialize();
    return executor;
  }

}
