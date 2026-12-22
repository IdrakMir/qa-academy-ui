"""Общие настройки для всех тестов.

pytest сам находит этот файл. Функции с @pytest.fixture называются фикстурами:
они готовят то, что нужно тесту (например, браузер), и убирают за собой.
Чтобы получить фикстуру, достаточно написать её имя в скобках теста:

    def test_something(driver, base_url):
        ...
"""

import os
from pathlib import Path

import pytest
from dotenv import load_dotenv
from selenium import webdriver

load_dotenv(Path(__file__).parent / ".env")  # читаем настройки из .env, если он есть

DEFAULT_URL = "https://desktop-99sc977.taile17cbf.ts.net:8443"


def pytest_addoption(parser):
    """Добавляем свой ключ запуска: pytest --headless"""
    parser.addoption("--headless", action="store_true", help="не показывать окно браузера")


@pytest.fixture(scope="session")
def base_url():
    """Адрес сайта без слэша в конце."""
    return (os.getenv("BASE_URL") or DEFAULT_URL).rstrip("/")


@pytest.fixture
def driver(request):
    """Открывает новый чистый Chrome для каждого теста и закрывает его в конце."""
    options = webdriver.ChromeOptions()
    options.add_argument("--window-size=1400,1000")
    if request.config.getoption("--headless"):
        options.add_argument("--headless=new")

    # Драйвер скачивать не нужно: Selenium подберёт его сам.
    browser = webdriver.Chrome(options=options)

    yield browser  # здесь выполняется тест

    browser.quit()  # эта строка выполнится, даже если тест упал
