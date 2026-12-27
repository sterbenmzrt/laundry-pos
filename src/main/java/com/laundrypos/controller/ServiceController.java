package com.laundrypos.controller;

import com.laundrypos.config.AuthInterceptor;
import com.laundrypos.dto.ServiceForm;
import com.laundrypos.model.LaundryService;
import com.laundrypos.service.LaundryCatalogService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller pengelolaan master layanan laundry (khusus peran {@code ADMIN}).
 */
@Controller
@RequestMapping("/services")
public class ServiceController {

    private final LaundryCatalogService catalogService;

    /**
     * Membuat instance controller master layanan.
     *
     * @param catalogService layanan katalog layanan laundry
     */
    public ServiceController(LaundryCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * Menampilkan daftar seluruh layanan laundry dan formulir tambah layanan baru.
     *
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code services}
     */
    @GetMapping
    public String listServices(HttpSession session, Model model) {
        model.addAttribute("services", catalogService.getAllServices());
        if (!model.containsAttribute("serviceForm")) {
            model.addAttribute("serviceForm", new ServiceForm());
        }
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "services");
        return "services";
    }

    /**
     * Menyimpan layanan laundry baru.
     *
     * @param serviceForm        data formulir layanan
     * @param bindingResult      hasil validasi
     * @param session            sesi HTTP pengguna aktif
     * @param model              model tampilan jika validasi gagal
     * @param redirectAttributes pesan kilat konfirmasi
     * @return pengalihan ke {@code /services} atau tampilan ulang jika tidak valid
     */
    @PostMapping
    public String createService(@Valid @ModelAttribute("serviceForm") ServiceForm serviceForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("services", catalogService.getAllServices());
            model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
            model.addAttribute("activePage", "services");
            return "services";
        }

        LaundryService created = catalogService.createService(
                serviceForm.getName(),
                serviceForm.getCategory(),
                serviceForm.getBasePrice(),
                serviceForm.getEstimatedHours(),
                serviceForm.isActive()
        );
        redirectAttributes.addFlashAttribute("successMessage",
                "Layanan '" + created.getName() + "' berhasil ditambahkan.");
        return "redirect:/services";
    }

    /**
     * Menampilkan formulir ubah data layanan laundry.
     *
     * @param id      ID layanan
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code service-edit}
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, HttpSession session, Model model) {
        LaundryService service = catalogService.getServiceById(id);
        ServiceForm form = new ServiceForm();
        form.setName(service.getName());
        form.setCategory(service.getCategory());
        form.setBasePrice(service.getBasePrice());
        form.setEstimatedHours(service.getEstimatedHours());
        form.setActive(service.isActive());

        model.addAttribute("serviceId", id);
        model.addAttribute("serviceForm", form);
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "services");
        return "service-edit";
    }

    /**
     * Memproses pembaruan data layanan laundry.
     *
     * @param id                 ID layanan
     * @param serviceForm        data layanan terbaru
     * @param bindingResult      hasil validasi
     * @param session            sesi HTTP pengguna aktif
     * @param model              model tampilan jika gagal
     * @param redirectAttributes pesan kilat konfirmasi
     * @return pengalihan ke {@code /services}
     */
    @PostMapping("/{id}/edit")
    public String updateService(@PathVariable("id") Long id,
                                @Valid @ModelAttribute("serviceForm") ServiceForm serviceForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("serviceId", id);
            model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
            model.addAttribute("activePage", "services");
            return "service-edit";
        }

        LaundryService updated = catalogService.updateService(
                id,
                serviceForm.getName(),
                serviceForm.getCategory(),
                serviceForm.getBasePrice(),
                serviceForm.getEstimatedHours(),
                serviceForm.isActive()
        );
        redirectAttributes.addFlashAttribute("successMessage",
                "Layanan '" + updated.getName() + "' berhasil diperbarui.");
        return "redirect:/services";
    }

    /**
     * Mengubah status aktif/nonaktif suatu layanan.
     *
     * @param id                 ID layanan
     * @param active             status aktif baru
     * @param redirectAttributes pesan kilat konfirmasi
     * @return pengalihan ke {@code /services}
     */
    @PostMapping("/{id}/toggle")
    public String toggleService(@PathVariable("id") Long id,
                                @RequestParam("active") boolean active,
                                RedirectAttributes redirectAttributes) {
        catalogService.toggleServiceActive(id, active);
        redirectAttributes.addFlashAttribute("successMessage",
                active ? "Layanan berhasil diaktifkan kembali." : "Layanan berhasil dinonaktifkan.");
        return "redirect:/services";
    }
}
