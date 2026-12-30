package ofju.usuarios.client.informationprofile;

import java.util.List;

public record CatalogItemPage(Pagination pagination, List<CatalogItem> data) {

    public record Pagination(int limit, int offset, long totalItems) {
    }

    public record CatalogItem(String code, boolean activeIndicator) {
    }
}
