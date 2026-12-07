/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.testtool.cli.command;

import cherry.testtool.cli.service.InvokeService;
import cherry.testtool.cli.service.StubConfigService;
import picocli.CommandLine;

/**
 * コマンド層のテスト用の{@link CommandLine.IFactory}。
 * <p>
 * 本番ではpicocli-spring-boot-starterがSpringコンテキストからコマンドを生成するが、テストではSpringを起動せず
 * (起動時に引数なしで実行されUsageが出るため)、サービスを受け取るコマンドだけをモックのサービスで生成する。
 * それ以外のクラス({@link RootCommand}、{@link StubConfigCommand}、Picocli内部のクラス)は
 * {@link CommandLine#defaultFactory()}に委ねる。
 */
public final class TestCommandFactory implements CommandLine.IFactory {

    private final InvokeService invokeService;

    private final StubConfigService stubConfigService;

    private final CommandLine.IFactory defaultFactory = CommandLine.defaultFactory();

    public TestCommandFactory(InvokeService invokeService, StubConfigService stubConfigService) {
        this.invokeService = invokeService;
        this.stubConfigService = stubConfigService;
    }

    @Override
    public <K> K create(Class<K> cls) throws Exception {
        if (cls == InvokeCommand.class) {
            return cls.cast(new InvokeCommand(invokeService));
        }
        if (cls == StubConfigRegisterCommand.class) {
            return cls.cast(new StubConfigRegisterCommand(stubConfigService));
        }
        if (cls == StubConfigClearCommand.class) {
            return cls.cast(new StubConfigClearCommand(stubConfigService));
        }
        if (cls == StubConfigShowCommand.class) {
            return cls.cast(new StubConfigShowCommand(stubConfigService));
        }
        return defaultFactory.create(cls);
    }

}
