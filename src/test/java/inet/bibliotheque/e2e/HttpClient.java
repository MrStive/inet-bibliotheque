package inet.bibliotheque.e2e;

import static io.cucumber.spring.CucumberTestContext.SCOPE_CUCUMBER_GLUE;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.List;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@Component
@Scope(SCOPE_CUCUMBER_GLUE)
public class HttpClient {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private MvcResult lastResult;

    public HttpClient(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    public MvcResult post(String path, Object body) throws Exception {
        lastResult =
                mockMvc.perform(
                                MockMvcRequestBuilders.post(path)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsBytes(body)))
                        .andReturn();
        return lastResult;
    }

    public MvcResult get(String pathTemplate, Object... uriVariables) throws Exception {
        lastResult = mockMvc.perform(MockMvcRequestBuilders.get(pathTemplate, uriVariables)).andReturn();
        return lastResult;
    }

    public int lastStatus() {
        return lastResult.getResponse().getStatus();
    }

    public String lastBodyAsString() throws Exception {
        return lastResult.getResponse().getContentAsString();
    }

    public <T> T readBody(Class<T> bodyType) throws Exception {
        return objectMapper.readValue(lastResult.getResponse().getContentAsByteArray(), bodyType);
    }

    public <T> List<T> readBodyList(Class<T[]> arrayType) throws Exception {
        return Arrays.asList(objectMapper.readValue(lastResult.getResponse().getContentAsByteArray(), arrayType));
    }
}
