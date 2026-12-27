package com.example.projet_chifaa.home;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;

/**
 * Témoignages réels publiés par des organismes reconnus.
 *
 * <p>L'application n'affiche qu'un court résumé et renvoie au site d'origine : le texte
 * complet appartient à l'organisme. Ne jamais ajouter de témoignage inventé, ni présenter une
 * personne comme guérie si la source ne le dit pas. Les images sont des illustrations, pas
 * des portraits.</p>
 */
public enum Story {
    // La Fondation ARC réunit ses témoignages sur une page : l'ancre (#) mène au bon.
    EMMANUELLE(R.string.story_emmanuelle_title, R.string.story_emmanuelle_summary,
            R.string.story_emmanuelle_category, R.string.source_arc, R.drawable.ill_story_sunrise,
            "https://www.fondation-arc.org/agir-ensemble/je-decouvre-des-temoignages/#emmanuelle-cancer-du-sein"),
    LEILA(R.string.story_leila_title, R.string.story_leila_summary,
            R.string.story_leila_category, R.string.source_arc, R.drawable.ill_story_bloom,
            "https://www.fondation-arc.org/agir-ensemble/je-decouvre-des-temoignages/#leila-cancer-du-sein"),
    FLORENCE(R.string.story_florence_title, R.string.story_florence_summary,
            R.string.story_florence_category, R.string.source_arc, R.drawable.ill_story_summit,
            "https://www.fondation-arc.org/agir-ensemble/je-decouvre-des-temoignages/#florence-touchee-par-deux-cancers"),
    CORINNE(R.string.story_corinne_title, R.string.story_corinne_summary,
            R.string.story_corinne_category, R.string.source_curie, R.drawable.ill_story_support,
            "https://curie.fr/temoignage-de-corinne-soignee-pour-un-cancer-du-sein"),
    DINA(R.string.story_dina_title, R.string.story_dina_summary,
            R.string.story_dina_category, R.string.source_curie, R.drawable.ill_story_research,
            "https://curie.fr/temoignage-de-dina-soignee-linstitut-curie-pour-un-cancer-du-sein"),
    STEPHANIE(R.string.story_stephanie_title, R.string.story_stephanie_summary,
            R.string.story_stephanie_category, R.string.source_aphp, R.drawable.ill_story_butterfly,
            "https://www.fondationaphp.fr/parcours-express-cancer-sein-temoignage/"),
    LAIKA(R.string.story_laika_title, R.string.story_laika_summary,
            R.string.story_laika_category, R.string.source_aphp, R.drawable.ill_story_music,
            "https://www.fondationaphp.fr/parcours-express-cancer-sein-temoignage-2/");

    @StringRes
    public final int titleRes;
    @StringRes
    public final int summaryRes;
    @StringRes
    public final int categoryRes;
    /** Organisme qui a publié le témoignage. */
    @StringRes
    public final int sourceRes;
    @DrawableRes
    public final int imageRes;
    /** Page d'origine, ouverte dans le navigateur. */
    public final String url;

    Story(@StringRes int titleRes, @StringRes int summaryRes, @StringRes int categoryRes,
          @StringRes int sourceRes, @DrawableRes int imageRes, String url) {
        this.titleRes = titleRes;
        this.summaryRes = summaryRes;
        this.categoryRes = categoryRes;
        this.sourceRes = sourceRes;
        this.imageRes = imageRes;
        this.url = url;
    }
}
