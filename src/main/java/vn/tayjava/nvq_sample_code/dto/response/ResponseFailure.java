package vn.tayjava.nvq_sample_code.dto.response;

public class ResponseFailure extends ResponseData{
    public ResponseFailure(String message, int status) {
        super(status,message);
    }
}
