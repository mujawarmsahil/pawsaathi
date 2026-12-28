package in.pawsaathi.service;

import in.pawsaathi.model.ServiceAreaResponse;
import in.pawsaathi.model.ServiceCatalogResponse;

import java.util.List;

public interface CatalogService {
    List<ServiceCatalogResponse> services();

    List<ServiceAreaResponse> areas();
}
