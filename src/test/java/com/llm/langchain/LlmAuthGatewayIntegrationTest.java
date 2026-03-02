
// import com.llm.langchain.service.LlmSessionCache;
// import com.llm.langchain.service.GatewayKeyClient;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
// import org.springframework.test.context.ActiveProfiles;

// import static com.github.tomakehurst.wiremock.client.WireMock.*;
// import static org.assertj.core.api.Assertions.assertThat;

// @SpringBootTest
// @ActiveProfiles("test")
// @AutoConfigureWireMock(port = 0) // random port
// class LlmAuthGatewayIntegrationTest {

// @Autowired
// LlmSessionCache cache;

// @Test
// void refreshBlocking_populatesCache_usingMockOAuthAndGateway() {
// stubFor(post(urlEqualTo("/oauth2/token"))
// .willReturn(aResponse()
// .withHeader("Content-Type", "application/json")
// .withBody("""
// {
// "access_token": "mock-access-token",
// "token_type": "Bearer",
// "expires_in": 3600
// }
// """)));

// stubFor(post(urlEqualTo("/llm/key"))
// .withHeader("Authorization", equalTo("Bearer mock-access-token"))
// .willReturn(aResponse()
// .withHeader("Content-Type", "application/json")
// .withBody("""
// {
// "apiKey": "mock-model-key",
// "expiresInSeconds": 480
// }
// """)));

// cache.refreshBlocking();

// var model = cache.getChatModel();
// assertThat(model).isNotNull();

// verify(postRequestedFor(urlEqualTo("/oauth2/token")));
// verify(postRequestedFor(urlEqualTo("/llm/key"))
// .withHeader("Authorization", equalTo("Bearer mock-access-token")));
// }
// }