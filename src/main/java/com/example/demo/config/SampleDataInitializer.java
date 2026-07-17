package com.example.demo.config;

import com.example.demo.model.Cmcm20;
import com.example.demo.model.Cmcm23;
import com.example.demo.model.Cmcm23Id;
import com.example.demo.repo.Cmcm20Repository;
import com.example.demo.repo.Cmcm23Repository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SampleDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final Cmcm20Repository cmcm20Repository;
    private final Cmcm23Repository cmcm23Repository;

    public SampleDataInitializer(Cmcm20Repository cmcm20Repository, Cmcm23Repository cmcm23Repository) {
        this.cmcm20Repository = cmcm20Repository;
        this.cmcm23Repository = cmcm23Repository;
    }

    @Override
    public void run(String... args) {
        if (cmcm20Repository.findByUserName("user").isPresent()) {
            log.info("Seed user already exists. skip initial data.");
            return;
        }

        Integer maxUserId = cmcm20Repository.findMaxUserId();
        int newUserId = (maxUserId == null ? 0 : maxUserId) + 1;

        Cmcm20 user = new Cmcm20();
        user.setUserId(newUserId);
        user.setUserName("user");
        user.setPassword("password");
        user.setMukouFlag("0");
        user.setUserNameText("テストユーザー");
        cmcm20Repository.save(user);

        Cmcm23 f1 = favorite(newUserId, "M001", "T001", "利用者管理", "利用者検索", 1);
        Cmcm23 f2 = favorite(newUserId, "M002", "T001", "請求", "請求一覧", 2);
        Cmcm23 f3 = favorite(newUserId, "M003", "T001", "帳票", "月次レポート", 3);
        cmcm23Repository.saveAll(List.of(f1, f2, f3));

        log.info("Seed data inserted. loginId=user, password=password, userId={}", newUserId);
    }

    private Cmcm23 favorite(int userId, String menuId, String torihikiId, String gyoumuName,
                            String kinouName, int junjo) {
        Cmcm23Id id = new Cmcm23Id();
        id.setUserId(userId);
        id.setGyoumuMenuId(menuId);
        id.setTorihikiId(torihikiId);

        Cmcm23 row = new Cmcm23();
        row.setId(id);
        row.setGyoumuName(gyoumuName);
        row.setKinouName(kinouName);
        row.setJunjo(junjo);
        return row;
    }
}
