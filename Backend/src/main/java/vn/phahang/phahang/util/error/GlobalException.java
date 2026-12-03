package vn.phahang.phahang.util.error;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
<<<<<<< HEAD
=======
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
>>>>>>> 41bf2f7 (Update Backend)
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import vn.phahang.phahang.domain.RestResponse;

@RestControllerAdvice
public class GlobalException {

    // 1. Xử lý lỗi nghiệp vụ & ID không hợp lệ (400 Bad Request)
    // Bao gồm cả RuntimeException ném từ Service (ví dụ: "Không tìm thấy sản phẩm", "Chỉ chấp nhận ảnh...")
    @ExceptionHandler(value = {
            IdInvalidException.class,
            IllegalArgumentException.class,
            RuntimeException.class
    })
    public ResponseEntity<RestResponse<Object>> handleBusinessException(RuntimeException ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.BAD_REQUEST.value());
        res.setError("Bad Request");
        res.setMessage(ex.getMessage() != null ? ex.getMessage() : "Yêu cầu không hợp lệ!");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    // 2. Xử lý lỗi Validation dữ liệu đầu vào (@Valid) (400 Bad Request)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RestResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();

        String errorMessage = fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.BAD_REQUEST.value());
        res.setError("Validation Error");
        res.setMessage(errorMessage);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    // 3. Xử lý lỗi truyền sai kiểu tham số URL / thiếu tham số / sai định dạng JSON (400 Bad Request)
    @ExceptionHandler(value = {
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<RestResponse<Object>> handleBadRequestFormat(Exception ex) {
        String message = "Dữ liệu hoặc tham số gửi lên không đúng định dạng!";
        if (ex instanceof MethodArgumentTypeMismatchException mismatchEx) {
            message = "Tham số '" + mismatchEx.getName() + "' không đúng kiểu dữ liệu yêu cầu!";
        } else if (ex instanceof MissingServletRequestParameterException missingEx) {
            message = "Thiếu tham số bắt buộc: '" + missingEx.getParameterName() + "'";
        }

        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.BAD_REQUEST.value());
        res.setError("Invalid Parameter");
        res.setMessage(message);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

<<<<<<< HEAD
    // 4. Xử lý tất cả các lỗi hệ thống còn lại (Lỗi 500)
    @ExceptionHandler(value = Exception.class)
=======
    // 4. Xử lý lỗi upload file vượt quá dung lượng cho phép của Spring (413 Payload Too Large)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<RestResponse<Object>> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.PAYLOAD_TOO_LARGE.value());
        res.setError("Payload Too Large");
        res.setMessage("Dung lượng file tải lên vượt quá giới hạn cho phép!");

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(res);
    }

    // 5. Xử lý lỗi sai thông tin đăng nhập (401 Unauthorized)
    @ExceptionHandler(value = {
            UsernameNotFoundException.class,
            BadCredentialsException.class
    })
    public ResponseEntity<RestResponse<Object>> handleLoginException(Exception ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.UNAUTHORIZED.value());
        res.setError("Unauthorized");
        res.setMessage("Email hoặc mật khẩu không chính xác!");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
    }

    // 6. Xử lý lỗi không có quyền truy cập tài nguyên (403 Forbidden)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RestResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.FORBIDDEN.value());
        res.setError("Forbidden");
        res.setMessage("Bạn không có quyền thực hiện thao tác này!");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(res);
    }

    // 7. Xử lý lỗi sai đường dẫn API (404 Not Found)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RestResponse<Object>> handleNoResourceFoundException(NoResourceFoundException ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.NOT_FOUND.value());
        res.setError("Not Found");
        res.setMessage("Đường dẫn API không tồn tại trong hệ thống!");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
    }

    // 8. Xử lý lỗi gọi sai phương thức HTTP như GET thay vì POST/PUT/DELETE (405 Method Not Allowed)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<RestResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.METHOD_NOT_ALLOWED.value());
        res.setError("Method Not Allowed");
        res.setMessage("Phương thức '" + ex.getMethod() + "' không được hỗ trợ cho đường dẫn này!");

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(res);
    }

    // 9. Xử lý tất cả các lỗi hệ thống chưa lường trước (500 Internal Server Error)
    @ExceptionHandler(Exception.class)
>>>>>>> 41bf2f7 (Update Backend)
    public ResponseEntity<RestResponse<Object>> handleAllExceptions(Exception ex) {
        RestResponse<Object> res = new RestResponse<>();
        res.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        res.setError("Internal Server Error");
        res.setMessage("Hệ thống gặp sự cố bất ngờ. Vui lòng thử lại sau!");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }
}