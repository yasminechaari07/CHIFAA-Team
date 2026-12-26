package com.example.projet_chifaa.directory;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.example.projet_chifaa.profile.Governorate;

import java.util.List;
import java.util.stream.Collectors;

/** Filtres de l'annuaire. Ils restent en place quand on change d'onglet. */
public class DirectoryViewModel extends ViewModel {

    /** null = tous les gouvernorats. */
    @Nullable
    Governorate governorate;
    /** null = tous les types. */
    @Nullable
    ServiceType type;

    boolean hasFilter() {
        return governorate != null || type != null;
    }

    /** Sans réseau : les mêmes filtres que le serveur, sur la copie du téléphone. */
    List<HelpService> filterOffline(List<HelpService> services) {
        return services.stream()
                .filter(service -> governorate == null || service.governorate == governorate)
                .filter(service -> type == null || service.type == type)
                .collect(Collectors.toList());
    }
}
