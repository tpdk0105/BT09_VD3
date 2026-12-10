package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.CloudinaryUploadResult;
import vn.iotstar.service.EmailService;

@SpringBootTest
class Bt1Vd3ApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private EmailService emailService;

    @MockitoBean
    private CloudinaryService cloudinaryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void homeIsPublicAndProtectedRoutesRedirect() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dashboard")))
                .andExpect(content().string(containsString("Total Users")))
                .andExpect(content().string(containsString("Total Products")));

        mockMvc.perform(get("/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/users"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void userRoleCanCrudProductWithCloudinaryButForbiddenOnUsers() throws Exception {
        when(cloudinaryService.upload(any()))
                .thenReturn(new CloudinaryUploadResult("https://res.cloudinary.com/demo/image/upload/sample.jpg", "shop/products/sample"));

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "user01")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(get("/users").session(session))
                .andExpect(status().isForbidden());

        MockMultipartFile imageFile = new MockMultipartFile(
                "image", "phone.png", "image/png", "fake-image-bytes".getBytes());

        mockMvc.perform(multipart("/products/create")
                        .file(imageFile)
                        .session(session)
                        .with(csrf())
                        .param("name", "iPhone 17 Pro")
                        .param("description", "Flagship phone")
                        .param("price", "30000000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        mockMvc.perform(get("/products").session(session).param("keyword", "iPhone"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("iPhone 17 Pro")))
                .andExpect(content().string(containsString("https://res.cloudinary.com/demo/image/upload/sample.jpg")));
    }

    @Test
    void adminRoleCanAccessUsersAndProducts() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(get("/users").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quản lý Users")))
                .andExpect(content().string(containsString("user01@gmail.com")));
    }

    @Test
    void registerVerifyOtpAndResetPasswordFlowWorks() throws Exception {
        AtomicReference<String> capturedOtp = new AtomicReference<>();
        doAnswer(invocation -> {
            capturedOtp.set(invocation.getArgument(1));
            return null;
        }).when(emailService).sendOtp(eq("newuser@gmail.com"), anyString(), anyString());

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("username", "newuser")
                        .param("email", "newuser@gmail.com")
                        .param("fullName", "Người Dùng Mới")
                        .param("password", "123456")
                        .param("confirmPassword", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-otp?email=newuser@gmail.com"));

        mockMvc.perform(post("/verify-otp")
                        .with(csrf())
                        .param("email", "newuser@gmail.com")
                        .param("otp", capturedOtp.get()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/forgot-password")
                        .with(csrf())
                        .param("email", "newuser@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/reset-password"));

        mockMvc.perform(post("/reset-password")
                        .with(csrf())
                        .param("email", "newuser@gmail.com")
                        .param("otp", capturedOtp.get())
                        .param("password", "654321")
                        .param("confirmPassword", "654321"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "newuser")
                        .param("password", "654321"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
