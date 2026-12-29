package edu.sst.volunteershifthub;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.sst.volunteershifthub.controller.OrganizerProfileController;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrganizerProfileController.class)
class ErrorHandlingTest {
  @Autowired MockMvc mvc;
  @MockitoBean OrganizerProfileService service;

  @Test
  void unexpectedExceptionReturnsSafe500() throws Exception {
    when(service.findAll(0, 10))
        .thenThrow(new IllegalStateException("secret database information"));
    mvc.perform(get("/api/profiles"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").value("Internal server error"))
        .andExpect(jsonPath("$.path").value("/api/profiles"))
        .andExpect(jsonPath("$.errors").isEmpty())
        .andExpect(jsonPath("$.trace").doesNotExist());
  }

  @Test
  void invalidServiceRequestReturns400() throws Exception {
    when(service.findAll(0, 10)).thenThrow(new InvalidRequestException("Invalid paging"));
    mvc.perform(get("/api/profiles"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Invalid paging"))
        .andExpect(jsonPath("$.errors").isEmpty());
  }
}
