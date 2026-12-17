import React from 'react';
import { useNavigate } from 'react-router-dom';
import { IconLock } from '@tabler/icons-react';
import classes from './LoginRequired.module.css';

const LoginRequired = ({ message = '이 페이지를 이용하려면 로그인이 필요해요' }) => {
    const navigate = useNavigate();

    return (
        <div className={classes.container}>
            <div className={classes.iconWrap}>
                <IconLock size={40} stroke={1.5} />
            </div>
            <h2 className={classes.title}>로그인이 필요합니다</h2>
            <p className={classes.desc}>{message}</p>
            <button className={classes.loginBtn} onClick={() => navigate('/')}>
                로그인하러 가기
            </button>
        </div>
    );
};

export default LoginRequired;
