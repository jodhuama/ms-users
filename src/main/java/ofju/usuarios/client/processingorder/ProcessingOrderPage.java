package ofju.usuarios.client.processingorder;

import java.util.List;

public record ProcessingOrderPage(Pagination pagination, List<ProcessingOrderItem> data) {

    public record Pagination(int limit, int offset, long totalItems) {
    }
}
