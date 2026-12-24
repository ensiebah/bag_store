package com.secondhand.bag_store.content.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.content.dto.SiteContentRequest;
import com.secondhand.bag_store.content.dto.SiteContentResponse;
import com.secondhand.bag_store.content.entity.SiteContent;
import com.secondhand.bag_store.content.repository.SiteContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Backs the three editable static pages (About Us, Contact Us, Return
 * Policy). Only the keys in ALLOWED_KEYS are valid; anything else is a
 * bad request. Whenever an admin hasn't saved a page yet, callers get
 * DEFAULTS instead of an empty page, so the site never shows a blank
 * "درباره ما" just because nobody has touched it in the admin panel.
 */
@Service
@Transactional
public class SiteContentService {

    public static final String ABOUT_US = "about-us";
    public static final String CONTACT_US = "contact-us";
    public static final String RETURN_POLICY = "return-policy";

    private static final List<String> ALLOWED_KEYS = List.of(ABOUT_US, CONTACT_US, RETURN_POLICY);

    private static final Map<String, SiteContentResponse> DEFAULTS = buildDefaults();

    private final SiteContentRepository siteContentRepository;

    public SiteContentService(SiteContentRepository siteContentRepository) {
        this.siteContentRepository = siteContentRepository;
    }

    @Transactional(readOnly = true)
    public SiteContentResponse getByKey(String pageKey) {

        validateKey(pageKey);

        return siteContentRepository.findByPageKey(pageKey)
                .map(this::mapToResponse)
                .orElseGet(() -> DEFAULTS.get(pageKey));
    }

    @Transactional(readOnly = true)
    public List<SiteContentResponse> getAllForAdmin() {

        return ALLOWED_KEYS.stream()
                .map(this::getByKey)
                .toList();
    }

    public SiteContentResponse update(String pageKey, SiteContentRequest request) {

        validateKey(pageKey);

        SiteContent content = siteContentRepository.findByPageKey(pageKey)
                .orElseGet(() -> {
                    SiteContent fresh = new SiteContent();
                    fresh.setPageKey(pageKey);
                    return fresh;
                });

        content.setTitle(request.getTitle().trim());
        content.setBody(request.getBody().trim());

        return mapToResponse(siteContentRepository.save(content));
    }

    private void validateKey(String pageKey) {

        if (pageKey == null || !ALLOWED_KEYS.contains(pageKey)) {

            throw new BadRequestException("صفحه‌ی نامعتبر است");
        }
    }

    private SiteContentResponse mapToResponse(SiteContent content) {

        return new SiteContentResponse(
                content.getPageKey(),
                content.getTitle(),
                content.getBody(),
                content.getUpdatedAt()
        );
    }

    private static Map<String, SiteContentResponse> buildDefaults() {

        Map<String, SiteContentResponse> defaults = new LinkedHashMap<>();

        defaults.put(ABOUT_US, new SiteContentResponse(
                ABOUT_US,
                "بیش از یک کیف",
                """
                مقدم از علاقه به طراحی مینیمال و متریال واقعی شکل گرفت. ما باور داریم هر کیف باید هم زیبا باشد، هم روزمره، و هم ماندگار.

                از کیف دوشی و دستی تا کوله و کراس‌بادی — هر مدل با دقت در فرم، دوخت و جزئیات فلزی انتخاب می‌شود تا استایل شما را بدون اغراق کامل کند.

                تجربه‌ی خرید در مقدم باید لوکس و مطمئن باشد: اصالت کالا، ارسال سریع و پشتیبانی واقعی.
                """.strip(),
                null
        ));

        defaults.put(CONTACT_US, new SiteContentResponse(
                CONTACT_US,
                "ارتباط با ما",
                """
                ایمیل: [ایمیل پشتیبانی]
                تلفن: [شماره تماس]
                آدرس: [آدرس فروشگاه/دفتر، در صورت وجود]
                """.strip(),
                null
        ));

        defaults.put(RETURN_POLICY, new SiteContentResponse(
                RETURN_POLICY,
                "قوانین بازگشت کالا",
                """
                ## مهلت بازگشت کالا
                مشتریان تا [تعداد روز] روز پس از دریافت کالا می‌توانند درخواست بازگشت ثبت کنند.

                ## شرایط بازگشت کالا
                کالا باید بدون استفاده، با بسته‌بندی اصلی و کامل، همراه با فاکتور خرید باشد.

                ## نحوه بازگشت وجه
                پس از تایید بازگشت کالا، مبلغ پرداختی حداکثر تا [تعداد روز] روز کاری به حساب/کارت خریدار بازگردانده می‌شود.

                ## تماس با پشتیبانی
                برای ثبت درخواست بازگشت کالا، از طریق صفحه ارتباط با ما با ما در تماس باشید.
                """.strip(),
                null
        ));

        return defaults;
    }
}
