package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.TransferRequest;
import com.buraksenyurt.training.dp.chain.common.TransferResult;

/*
    Chain of Responsibility: Talep, birbirine bağlı işleyicilerden (handler) sırayla geçer.
    Her halka ya talebi sonlandırır (ret) ya da bir sonrakine devreder.

    Zincirin ilerleme mantığı (check) burada bir kez yazılır ve final'dır.
    Alt sınıflar yalnızca kendi kuralını (verify) bilir; bir sonraki halkanın kim olduğunu bilmez.

    Gerçek hayattan tanıdık örnekler:
      - Jakarta Servlet Filter / JAX-RS ContainerRequestFilter zinciri
      - Spring Security filter chain
      - ASP.NET Core middleware pipeline (C# tarafındaki birebir karşılığı)

    Alternatif: Halkalar arasında durum taşınmıyorsa zincir, basit bir
    List<TransferCheck> üzerinde döngü olarak da kurulabilir (bkz. TransferChecks.chain).
    Klasik "next" referanslı yapı, bir halkanın sonrakini çağırmadan önce ve sonra
    iş yapması gerektiğinde (ör. süre ölçümü, transaction) gerçek değerini gösterir.
 */
public abstract class TransferCheck {

    private TransferCheck next;

    // Akıcı (fluent) kurulum için bir sonraki halkayı döner: a.linkWith(b).linkWith(c)
    public TransferCheck linkWith(TransferCheck next) {
        this.next = next;
        return next;
    }

    public final TransferResult check(TransferRequest request) {
        Optional<String> rejection = verify(request);
        if (rejection.isPresent()) {
            return TransferResult.reject(rejection.get());
        }
        if (next == null) {
            return TransferResult.approve();
        }
        return next.check(request);
    }

    // Kural ihlal edildiyse ret gerekçesi, aksi halde Optional.empty() döner.
    protected abstract Optional<String> verify(TransferRequest request);
}
