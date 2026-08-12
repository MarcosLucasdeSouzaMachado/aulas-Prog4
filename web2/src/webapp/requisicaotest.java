package webapp;
import  static org.junit.jupiter.api.Assertions.*;

public class requisicaotest {
    @org.junit.jupiter.api.Test
    void testPegarMetodoEUrl() {
        String documento = """
                GET /solicitarPudim.html HTTP/1.1
                Host: www.pudim.com.br
                Agent: mozilla
                
                """;
        requisicao r = new requisicao(documento);
        assertEquals("GET", r.getMetodo());
        assertEquals("/", r.getURL());
    }
}
