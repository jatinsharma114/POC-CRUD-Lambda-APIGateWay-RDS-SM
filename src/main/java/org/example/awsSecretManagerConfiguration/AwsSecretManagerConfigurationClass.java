package org.example.awsSecretManagerConfiguration;

import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import javax.sql.DataSource;

@Configuration
public class AwsSecretManagerConfigurationClass {

    /**
     * For the Testing you can passs the varaibles values from here.!
     */
//    @Value("${spring.cloud.aws.credentials.access-key}")
//    private String accessKey;
//    @Value("${spring.cloud.aws.credentials.secret-key}")
//    private String secretKey;

    private static final String RDS_SECRET_NAME = "rds-secret";

    private Gson gson = new Gson();

    @Bean
    public DataSource dataSource() {
        AwsSecrets secrets = getSecret();
        return DataSourceBuilder
                .create()
                //  .driverClassName("com.mysql.cj.jdbc.driver")
                .url("jdbc:" + secrets.getEngine() + "://" + secrets.getHost() + ":" + secrets.getPort() + "/deemodb")
                .username(secrets.getUsername())
                .password(secrets.getPassword())
                .build();
    }


    public AwsSecrets getSecret() {

        Region region = Region.of("us-east-1");

//        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(accessKey, secretKey);

        // Create a Secrets Manager client
        SecretsManagerClient client = SecretsManagerClient.builder()
                .region(region)
//                 .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();

        GetSecretValueRequest getSecretValueRequest = GetSecretValueRequest.builder()
                .secretId(RDS_SECRET_NAME)
                .build();

        GetSecretValueResponse getSecretValueResponse;

        try {
            getSecretValueResponse = client.getSecretValue(getSecretValueRequest);
        } catch (Exception e) {
            throw e;
        }

        if (getSecretValueResponse.secretString() != null) {
            String secret = getSecretValueResponse.secretString();
            return gson.fromJson(secret, AwsSecrets.class);
        }

        return null;
    }
}
