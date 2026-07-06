package my.test.chatroombackend.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.RefreshTokenDTO;
import my.test.chatroombackend.entity.dto.UserLoginDTO;
import my.test.chatroombackend.entity.dto.UserRegisterDTO;
import my.test.chatroombackend.entity.vo.OnlineStatusVO;
import my.test.chatroombackend.entity.vo.Result;
import my.test.chatroombackend.entity.vo.TokenVO;
import my.test.chatroombackend.service.IUserService;
import my.test.chatroombackend.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-03
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户控制器")
public class UserController {

    private final IUserService userService;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    private final JwtUtil jwtUtil;


    @PostMapping("/register")
    public Result<TokenVO> userRegister(
            @RequestBody @Valid
            UserRegisterDTO
            userRegisterDTO
    ){
        String encodedPassword = bCryptPasswordEncoder.encode(userRegisterDTO.getPassword());
        userRegisterDTO.setPassword( encodedPassword );

        userService.saveUser( userRegisterDTO );

        return Result.success( generateNewTokens(userRegisterDTO.getUsername()) );
    }

    private TokenVO generateNewTokens( String username ){
        String accessToken = jwtUtil.generateAccessToken(username);

        String refreshToken = jwtUtil.generateRefreshToken(username);

        TokenVO tokenVO = new TokenVO();
        tokenVO.setAccessToken(accessToken);
        tokenVO.setRefreshToken(refreshToken);

        return tokenVO;
    }

    @PostMapping("/login")
    public Result<TokenVO> userLogin(
            @RequestBody
            @Valid
            UserLoginDTO
            userLoginDTO
    ){

        userService.loginValidate(userLoginDTO);

        return Result.success( generateNewTokens(userLoginDTO.getUsername()) );

    }

    @PostMapping("/refresh")
    public Result<TokenVO> refreshToken(
            @RequestBody
            RefreshTokenDTO
            refreshTokenDTO
    ){
        String refreshToken = refreshTokenDTO.getRefreshToken();
        String username = jwtUtil.extractUsername(refreshToken);
        String tokenType = jwtUtil.extractType(refreshToken);

        if (!"refresh".equals(tokenType) || !jwtUtil.validateToken(
                refreshToken
        )) {
            return Result.fail("无效的 refresh token");
        }

        return Result.success( generateNewTokens(username) );

    }

    /*FOR TEST*/
    @GetMapping("/test")
    public Result<Void> test(){
        return Result.success();
    }

    @GetMapping("/online")
    public Result<OnlineStatusVO> getOnlineStatus(){
        return Result.success(
                userService.getOnlineStatus()
        );
    }



}
