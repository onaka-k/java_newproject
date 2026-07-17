package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.model.Cmcm23;
import com.example.demo.repo.Cmcm23Repository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PortalServiceTest {

    @Mock
    private Cmcm23Repository cmcm23Repository;

    @InjectMocks
    private PortalService service;

    @Test
    void getFavorites_正常系_取得結果を返す() {
        Cmcm23 f1 = new Cmcm23();
        f1.setGyoumuName("業務A");
        f1.setKinouName("機能A");
        Cmcm23 f2 = new Cmcm23();
        f2.setGyoumuName("業務B");
        f2.setKinouName("機能B");

        when(cmcm23Repository.findByIdUserIdOrderByJunjoAsc(1)).thenReturn(List.of(f1, f2));

        List<Cmcm23> result = service.getFavorites(1);

        assertEquals(2, result.size());
        verify(cmcm23Repository).findByIdUserIdOrderByJunjoAsc(1);
    }
}
