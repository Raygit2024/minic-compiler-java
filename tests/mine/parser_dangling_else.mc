int main() {
    bool a = true;
    bool b = false;
    int x = 0;

    if (a)
        if (b)
            x = 1;
        else
            x = 2;

    return x;
}