package missaomarte.android;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import missaomarte.application.CriadorMissao;
import missaomarte.application.RankingService;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.rede.ServidorHttp;
import missaomarte.infrastructure.ArquivoRankingRepository;
import java.io.File;
import java.util.Random;

public final class AndroidLauncher extends AndroidApplication {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        AndroidApplicationConfiguration cfg = new AndroidApplicationConfiguration();
        cfg.useImmersiveMode = true;
        Random random = new Random();
        initialize(new MissaoMarteGame(new CriadorMissao(random),
            new RankingService(new ArquivoRankingRepository(new File(getFilesDir(), "ranking.json").toPath())),
            random, false, new ServidorHttp(BuildConfig.SERVIDOR_PADRAO)), cfg);
    }
}
