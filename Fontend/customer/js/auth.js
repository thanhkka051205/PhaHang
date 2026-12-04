
/**
 * Script Đăng Nhập & Đăng Ký Khách Hàng
 * UI-05: Bắt buộc dấu * và lỗi tiếng Việt nội dòng.
 * Xử lý async/await và LocalStorage thông qua authStore.
 */

import { mountHeader } from '../components/header.js';
import { mountFooter } from '../components/footer.js';

import { authStore } from '../../shared/stores/authStore.js';
import { toast } from '../../shared/ui/toast.js';

import {
  showFieldError,
  clearFieldError,
  validateEmail,
  validatePhone
} from '../../shared/core/validate.js';


export function initAuthPage() {
  mountHeader();
  mountFooter();

  const container = document.getElementById('auth-container');

  if (!container) return;

  const isRegister = window.location.pathname.includes('register');

  // =====================================================
  // HÀM KHỞI TẠO ICON
  // =====================================================

  const refreshIcons = () => {
    window.lucide?.createIcons();
  };


  // =====================================================
  // TRANG ĐĂNG NHẬP
  // =====================================================

  if (!isRegister) {

    container.innerHTML = `
      <div class="max-w-md mx-auto bg-white rounded-2xl border border-slate-200 p-6 sm:p-8 shadow-xs space-y-6">

        <div class="text-center space-y-2">

          <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-[#DC2626] to-[#B91C1C] text-white flex items-center justify-center font-black mx-auto shadow-xs">
            <i data-lucide="tv" class="w-6 h-6"></i>
          </div>

          <h1 class="text-xl sm:text-2xl font-black text-slate-900 tracking-tight">
            Đăng Nhập Khách Hàng
          </h1>

          <p class="text-xs text-slate-500">
            Đăng nhập để theo dõi trạng thái đơn hàng và hồ sơ bảo hành điện tử
          </p>

        </div>

        <form id="login-form" class="space-y-4 text-xs" novalidate>

          <div class="space-y-1.5">

            <label class="block font-bold text-slate-700">
              Địa chỉ Email
              <span class="text-[#DC2626]">*</span>:
            </label>

            <div class="relative">

              <input
                type="email"
                id="login-email"
                value="khachhang@gmail.com"
                placeholder="email@example.com"
                autocomplete="email"
                class="w-full h-10 pl-9 pr-3.5 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] outline-hidden"
                required
              />

              <i data-lucide="mail" class="w-4 h-4 text-slate-400 absolute left-3 top-3 pointer-events-none"></i>

            </div>

          </div>


          <div class="space-y-1.5">

            <label class="block font-bold text-slate-700">
              Mật khẩu
              <span class="text-[#DC2626]">*</span>:
            </label>

            <div class="relative">

              <input
                type="password"
                id="login-password"
                value="123456"
                placeholder="Nhập mật khẩu..."
                autocomplete="current-password"
                class="w-full h-10 pl-9 pr-3.5 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] outline-hidden font-mono"
                required
              />

              <i data-lucide="lock" class="w-4 h-4 text-slate-400 absolute left-3 top-3 pointer-events-none"></i>

            </div>

          </div>


          <button
            type="submit"
            id="btn-login-submit"
            class="w-full h-11 rounded-xl bg-[#DC2626] hover:bg-[#B91C1C] text-white font-bold text-xs sm:text-sm shadow-btn-brand transition-all flex items-center justify-center gap-2 cursor-pointer mt-2"
          >

            <i data-lucide="log-in" class="w-4 h-4"></i>

            <span>Đăng Nhập Ngay</span>

          </button>

        </form>


        <div class="pt-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">

          <span>Chưa có tài khoản?</span>

          <a
            href="/customer/pages/register.html"
            class="font-bold text-[#DC2626] hover:underline"
          >
            Đăng ký tài khoản mới →
          </a>

        </div>


        <div class="p-3 bg-slate-50 rounded-xl border border-slate-200 text-[11px] text-slate-600 space-y-1 font-medium">

          <p class="font-bold text-slate-800">
            Tài khoản khách hàng thử nghiệm:
          </p>

          <p class="font-mono">
            Email: <strong>khachhang@gmail.com</strong>
            | Pass: <strong>123456</strong>
          </p>

          <div class="pt-1 border-t border-slate-200 text-[10px] text-slate-400">

            Nếu bạn là Quản trị viên hoặc Nhân viên Showroom:

            <a
              href="/admin/pages/login.html"
              class="text-[#DC2626] font-bold hover:underline"
            >
              Vào Cổng Admin riêng
            </a>

          </div>

        </div>

      </div>
    `;


    refreshIcons();


    const form = document.getElementById('login-form');
    const emailInput = document.getElementById('login-email');
    const passInput = document.getElementById('login-password');
    const submitBtn = document.getElementById('btn-login-submit');

    let isSubmitting = false;


    [emailInput, passInput].forEach(input => {

      input?.addEventListener('input', () => {
        clearFieldError(input);
      });

    });


    if (form) {

      form.addEventListener('submit', async (e) => {

        e.preventDefault();

        if (isSubmitting) return;

        clearFieldError(emailInput);
        clearFieldError(passInput);

        const email = emailInput.value.trim();
        const password = passInput.value;

        let hasError = false;


        // EMAIL

        if (!email) {

          showFieldError(
            emailInput,
            'Vui lòng nhập địa chỉ email.'
          );

          hasError = true;

        } else if (!validateEmail(email)) {

          showFieldError(
            emailInput,
            'Địa chỉ email không đúng định dạng.'
          );

          hasError = true;

        }


        // PASSWORD

        if (!password) {

          showFieldError(
            passInput,
            'Vui lòng nhập mật khẩu.'
          );

          hasError = true;

        }


        if (hasError) return;


        isSubmitting = true;

        const originalHTML = submitBtn.innerHTML;

        submitBtn.disabled = true;

        submitBtn.innerHTML = `
          <div class="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
          <span>Đang xác thực...</span>
        `;


        try {

          const user = await authStore.loginClient(
            email,
            password
          );

          toast.success(
            `Chào mừng ${user.fullName} đã quay trở lại!`
          );

          setTimeout(() => {

            window.location.href =
              '/customer/pages/home.html';

          }, 350);


        } catch (err) {

          const msg =
            err?.message ||
            'Email hoặc mật khẩu không chính xác.';

          showFieldError(passInput, msg);

          toast.error(msg);

          isSubmitting = false;

          submitBtn.disabled = false;
          submitBtn.innerHTML = originalHTML;

          refreshIcons();

        }

      });

    }


  } else {


    // =====================================================
    // TRANG ĐĂNG KÝ
    // =====================================================

    container.innerHTML = `
      <div class="max-w-md mx-auto bg-white rounded-2xl border border-slate-200 p-6 sm:p-8 shadow-xs space-y-6">

        <!-- HEADER -->

        <div class="text-center space-y-2">

          <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-[#DC2626] to-[#B91C1C] text-white flex items-center justify-center font-black mx-auto shadow-xs">

            <i data-lucide="user-plus" class="w-6 h-6"></i>

          </div>

          <h1 class="text-xl sm:text-2xl font-black text-slate-900 tracking-tight">
            Đăng Ký Tài Khoản Mới
          </h1>

          <p class="text-xs text-slate-500">
            Trở thành thành viên Pha Hằng để nhận voucher 50K và tích điểm bảo hành
          </p>

        </div>


        <!-- REGISTER FORM -->

        <form id="register-form" class="space-y-3.5 text-xs" novalidate>


          <!-- HỌ VÀ TÊN -->

          <div class="space-y-1">

            <label for="reg-name" class="block font-bold text-slate-700">
              Họ và tên
              <span class="text-[#DC2626]">*</span>:
            </label>

            <input
              type="text"
              id="reg-name"
              name="name"
              placeholder="Ví dụ: Trần Văn Nam"
              maxlength="100"
              autocomplete="name"
              class="w-full h-10 px-3.5 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] focus:ring-2 focus:ring-red-100 outline-hidden"
              required
            />

            <p id="name-error" class="hidden text-rose-600 text-[11px] font-semibold"></p>

          </div>


          <!-- EMAIL -->

          <div class="space-y-1">

            <label for="reg-email" class="block font-bold text-slate-700">
              Địa chỉ Email
              <span class="text-[#DC2626]">*</span>:
            </label>

            <input
              type="email"
              id="reg-email"
              name="email"
              placeholder="example@gmail.com"
              autocomplete="email"
              class="w-full h-10 px-3.5 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] focus:ring-2 focus:ring-red-100 outline-hidden"
              required
            />

            <p id="email-error" class="hidden text-rose-600 text-[11px] font-semibold"></p>

          </div>


          <!-- SỐ ĐIỆN THOẠI -->

          <div class="space-y-1">

            <label for="reg-phone" class="block font-bold text-slate-700">
              Số điện thoại
              <span class="text-[#DC2626]">*</span>:
            </label>

            <input
              type="tel"
              id="reg-phone"
              name="phone"
              placeholder="Ví dụ: 0988123456"
              maxlength="10"
              autocomplete="tel"
              class="w-full h-10 px-3.5 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] focus:ring-2 focus:ring-red-100 outline-hidden font-mono"
              required
            />

            <p id="phone-error" class="hidden text-rose-600 text-[11px] font-semibold"></p>

          </div>


          <!-- MẬT KHẨU -->

          <div class="space-y-1">

            <label for="reg-password" class="block font-bold text-slate-700">
              Mật khẩu
              <span class="text-[#DC2626]">*</span>:
            </label>

            <div class="relative">

              <input
                type="password"
                id="reg-password"
                name="password"
                placeholder="Nhập mật khẩu (tối thiểu 8 ký tự)"
                autocomplete="new-password"
                class="w-full h-10 px-3.5 pr-11 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] focus:ring-2 focus:ring-red-100 outline-hidden font-mono"
                required
              />

              <button
                type="button"
                id="toggle-password"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-[#DC2626]"
                aria-label="Hiện mật khẩu"
              >

                <i data-lucide="eye" class="w-4 h-4"></i>

              </button>

            </div>

            <p class="text-[10px] text-slate-400">
              Mật khẩu tối thiểu 8 ký tự, gồm chữ cái và chữ số.
            </p>

            <p id="password-error" class="hidden text-rose-600 text-[11px] font-semibold"></p>

          </div>


          <!-- XÁC NHẬN MẬT KHẨU -->

          <div class="space-y-1">

            <label for="reg-confirm-password" class="block font-bold text-slate-700">
              Xác nhận mật khẩu
              <span class="text-[#DC2626]">*</span>:
            </label>

            <div class="relative">

              <input
                type="password"
                id="reg-confirm-password"
                name="confirmPassword"
                placeholder="Nhập lại mật khẩu"
                autocomplete="new-password"
                class="w-full h-10 px-3.5 pr-11 border border-slate-200 rounded-xl font-semibold focus:border-[#DC2626] focus:ring-2 focus:ring-red-100 outline-hidden font-mono"
                required
              />

              <button
                type="button"
                id="toggle-confirm-password"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-[#DC2626]"
                aria-label="Hiện xác nhận mật khẩu"
              >

                <i data-lucide="eye" class="w-4 h-4"></i>

              </button>

            </div>

            <p id="confirm-password-error" class="hidden text-rose-600 text-[11px] font-semibold"></p>

          </div>


          <!-- ĐỒNG Ý ĐIỀU KHOẢN -->

          <div class="pt-2 space-y-1">

            <label class="flex items-start gap-2.5 cursor-pointer text-slate-600 text-[11px] leading-relaxed">

              <input
                type="checkbox"
                id="reg-consent"
                name="consent"
                class="mt-0.5 rounded text-[#DC2626] focus:ring-[#DC2626]"
                required
              />

              <span>

                Tôi đồng ý cho phép

                <strong class="text-slate-800">
                  Cửa hàng Điện Máy Pha Hằng
                </strong>

                thu thập và xử lý dữ liệu cá nhân theo quy định pháp luật để phục vụ việc đăng ký tài khoản, giao hàng và kích hoạt bảo hành điện tử.

                <a
                  href="/customer/pages/privacy.html"
                  class="font-bold text-[#DC2626] hover:underline"
                >
                  Xem chính sách bảo mật
                </a>.

              </span>

            </label>

            <p id="consent-error" class="hidden text-rose-600 text-[11px] font-semibold">
              ⚠️ Vui lòng đồng ý với chính sách xử lý dữ liệu cá nhân.
            </p>

          </div>


          <!-- NÚT ĐĂNG KÝ -->

          <button
            type="submit"
            id="btn-register-submit"
            class="w-full h-11 rounded-xl bg-[#DC2626] hover:bg-[#B91C1C] text-white font-bold text-xs sm:text-sm shadow-btn-brand transition-all flex items-center justify-center gap-2 cursor-pointer mt-3"
          >

            <i data-lucide="check-circle" class="w-4 h-4"></i>

            <span>Hoàn Tất Đăng Ký</span>

          </button>

        </form>


        <!-- ĐĂNG NHẬP -->

        <div class="pt-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">

          <span>Đã có tài khoản?</span>

          <a
            href="/customer/pages/login.html"
            class="font-bold text-[#DC2626] hover:underline"
          >
            Đăng nhập ngay →
          </a>

        </div>

      </div>
    `;


    refreshIcons();


    // =====================================================
    // LẤY CÁC PHẦN TỬ DOM
    // =====================================================

    const form = document.getElementById('register-form');

    const nameInput = document.getElementById('reg-name');
    const emailInput = document.getElementById('reg-email');
    const phoneInput = document.getElementById('reg-phone');

    const passInput = document.getElementById('reg-password');

    const confirmPassInput =
      document.getElementById('reg-confirm-password');

    const consentInput = document.getElementById('reg-consent');
    const consentErr = document.getElementById('consent-error');

    const submitBtn = document.getElementById('btn-register-submit');


    let isSubmitting = false;


    // =====================================================
    // HIỆN / ẨN MẬT KHẨU
    // =====================================================

    function setupPasswordToggle(inputId, buttonId) {

      const input = document.getElementById(inputId);
      const button = document.getElementById(buttonId);

      if (!input || !button) return;

      button.addEventListener('click', () => {

        const isHidden = input.type === 'password';

        input.type = isHidden ? 'text' : 'password';

        button.innerHTML = isHidden
          ? '<i data-lucide="eye-off" class="w-4 h-4"></i>'
          : '<i data-lucide="eye" class="w-4 h-4"></i>';

        button.setAttribute(
          'aria-label',
          isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'
        );

        refreshIcons();

      });

    }


    setupPasswordToggle(
      'reg-password',
      'toggle-password'
    );

    setupPasswordToggle(
      'reg-confirm-password',
      'toggle-confirm-password'
    );


    // =====================================================
    // XÓA LỖI KHI NHẬP LẠI
    // =====================================================

    const fields = [
      nameInput,
      emailInput,
      phoneInput,
      passInput,
      confirmPassInput
    ];


    fields.forEach(input => {

      input?.addEventListener('input', () => {
        clearFieldError(input);
      });

    });


    consentInput?.addEventListener('change', () => {
      consentErr?.classList.add('hidden');
    });


    // =====================================================
    // XỬ LÝ ĐĂNG KÝ
    // =====================================================

    if (form) {

      form.addEventListener('submit', async (e) => {

        e.preventDefault();

        if (isSubmitting) return;


        // XÓA LỖI CŨ

        fields.forEach(input => clearFieldError(input));

        consentErr?.classList.add('hidden');


        // LẤY DỮ LIỆU

        const name = nameInput.value.trim();
        const email = emailInput.value.trim();
        const phone = phoneInput.value.trim();

        // Không trim mật khẩu
        const password = passInput.value;
        const confirmPassword = confirmPassInput.value;

        const consent = consentInput.checked;


        let hasError = false;


        // 1. KIỂM TRA HỌ TÊN

        if (!name) {

          showFieldError(
            nameInput,
            'Vui lòng nhập họ và tên.'
          );

          hasError = true;

        } else if (name.length > 100) {

          showFieldError(
            nameInput,
            'Họ và tên không được vượt quá 100 ký tự.'
          );

          hasError = true;

        } else if (/\d/.test(name)) {

          showFieldError(
            nameInput,
            'Họ và tên không được chứa chữ số.'
          );

          hasError = true;

        }


        // 2. KIỂM TRA EMAIL

        if (!email) {

          showFieldError(
            emailInput,
            'Vui lòng nhập địa chỉ email.'
          );

          hasError = true;

        } else if (!validateEmail(email)) {

          showFieldError(
            emailInput,
            'Địa chỉ email không đúng định dạng.'
          );

          hasError = true;

        }


        // 3. KIỂM TRA SỐ ĐIỆN THOẠI

        if (!phone) {

          showFieldError(
            phoneInput,
            'Vui lòng nhập số điện thoại.'
          );

          hasError = true;

        } else if (!validatePhone(phone)) {

          showFieldError(
            phoneInput,
            'Số điện thoại phải gồm đúng 10 chữ số và bắt đầu bằng 0.'
          );

          hasError = true;

        }


        // 4. KIỂM TRA MẬT KHẨU

        if (!password) {

          showFieldError(
            passInput,
            'Vui lòng đặt mật khẩu.'
          );

          hasError = true;

        } else if (password.length < 8) {

          showFieldError(
            passInput,
            'Mật khẩu phải có tối thiểu 8 ký tự.'
          );

          hasError = true;

        } else if (/\s/.test(password)) {

          showFieldError(
            passInput,
            'Mật khẩu không được chứa khoảng trắng.'
          );

          hasError = true;

        } else if (
          !/[a-zA-Z]/.test(password) ||
          !/\d/.test(password)
        ) {

          showFieldError(
            passInput,
            'Mật khẩu phải bao gồm cả chữ cái và chữ số.'
          );

          hasError = true;

        }


        // 5. KIỂM TRA XÁC NHẬN MẬT KHẨU

        if (!confirmPassword) {

          showFieldError(
            confirmPassInput,
            'Vui lòng xác nhận mật khẩu.'
          );

          hasError = true;

        } else if (password !== confirmPassword) {

          showFieldError(
            confirmPassInput,
            'Mật khẩu xác nhận không khớp.'
          );

          hasError = true;

        }


        // 6. KIỂM TRA ĐIỀU KHOẢN

        if (!consent) {

          consentErr?.classList.remove('hidden');

          hasError = true;

        }


        // CÓ LỖI THÌ DỪNG

        if (hasError) return;


        // =================================================
        // BẮT ĐẦU GỬI ĐĂNG KÝ
        // =================================================

        isSubmitting = true;

        const originalHTML = submitBtn.innerHTML;

        submitBtn.disabled = true;

        submitBtn.innerHTML = `
          <div class="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
          <span>Đang tạo tài khoản...</span>
        `;


        try {

          const user = await authStore.registerClient({

            fullName: name,
            email,
            phone,
            password,
            agreedPrivacyPolicy: consent

          });


          // THÀNH CÔNG

          toast.success(
            `Đăng ký thành công! Chào mừng ${user.fullName}. Vui lòng đăng nhập.`
          );


          // CHUYỂN VỀ TRANG ĐĂNG NHẬP

          setTimeout(() => {

            window.location.href =
              '/customer/pages/login.html';

          }, 1000);


        } catch (err) {

          // XỬ LÝ LỖI

          const msg =
            err?.message ||
            'Đăng ký thất bại. Vui lòng thử lại!';

          const lowerMsg = msg.toLowerCase();


          if (lowerMsg.includes('email')) {

            showFieldError(emailInput, msg);

          } else if (
            lowerMsg.includes('điện thoại') ||
            lowerMsg.includes('phone') ||
            lowerMsg.includes('sđt')
          ) {

            showFieldError(phoneInput, msg);

          } else if (
            lowerMsg.includes('mật khẩu') ||
            lowerMsg.includes('password')
          ) {

            showFieldError(passInput, msg);

          }


          toast.error(msg);


        } finally {

          // KHÔI PHỤC NÚT ĐĂNG KÝ

          isSubmitting = false;

          submitBtn.disabled = false;

          submitBtn.innerHTML = originalHTML;

          refreshIcons();

        }

      });

    }

  }


  // =====================================================
  // KHỞI TẠO ICON TOÀN TRANG
  // =====================================================

  refreshIcons();

}


// =======================================================
// KHỞI CHẠY
// =======================================================

initAuthPage();
