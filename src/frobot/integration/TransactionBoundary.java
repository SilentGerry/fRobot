package frobot.integration;
import frobot.types.Result;
import java.util.function.Supplier;
/** Internal implementation seam, not an A03 service or database product. */
public interface TransactionBoundary {
    Result transact(Supplier<Result> work);
}
