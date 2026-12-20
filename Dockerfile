FROM ubuntu

WORKDIR /root/tests

COPY . .

RUN apt-get update -y
RUN apt-get upgrade -y
RUN apt install openjdk-26-jdk -y
RUN apt install git -y
RUN apt install maven -y
RUN apt-get install curl -y
RUN apt-get install gpg -y
RUN curl -fsSL https://dl.google.com/linux/linux_signing_key.pub | gpg --dearmor -o /usr/share/keyrings/google-chrome.gpg
RUN echo "deb [arch=amd64 signed-by=/usr/share/keyrings/google-chrome.gpg] http://dl.google.com/linux/chrome/deb/ stable main" | tee /etc/apt/sources.list.d/google-chrome.list
RUN apt-get update -y
RUN apt-get install google-chrome-stable -y

ENTRYPOINT ["mvn", "clean", "test", "$@"]
