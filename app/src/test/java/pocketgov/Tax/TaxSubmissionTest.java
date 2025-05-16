package pocketgov.Tax;

import static org.junit.Assert.assertEquals;

import com.pocketgov.storage.presenter.StorageContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.presenter.TaxPresenter;

import org.junit.Test;

import java.io.File;
import java.time.Year;
import java.util.UUID;


public class TaxSubmissionTest {
    StorageContract<Object> storageContract = new StoragePresenter<>();

    @Test
    public void testSubmission() {
        /*TaxInfo taxInfo = new TaxInfo(UUID.randomUUID(),"John Doe", "TAX123456",
        85000.00, 15000.00, new File("sample_tax_document.pdf"),
                Year.of(2024));

        TaxPresenter presenter = new TaxPresenter(storageContract);
        presenter.submitTaxReturn(taxInfo);*/

    }

}

