/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula.
 *
 * formula is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula> for further information.
 */

package de.featjar.analysis;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.computation.IComputation;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.computation.ComputeCNFFormula;
import de.featjar.formula.computation.ComputeNNFFormula;
import de.featjar.formula.structure.IFormula;
import de.featjar.base.data.Result;

/**
 * Retrieves a solution of the formula.
 * (supported by Cadical, Kissat, JavaSMT and SAT4J by implementing {@link IGetSolution})
 */
public class GetSolutionCommand extends ASolverCommand<List<Assignment>> {
    /**
     * Option for specifying the solver.
     */
    public static final Option<IGetSolution> SOLVER_TYPE = Options.newChoiceOption(
            "solver-type", name -> Result.ofOptional(
            GetSolution.getInstance().getSolverByName(name)),
            GetSolution.getInstance().getExtensions().stream()
                                .map(IAnalysis::getName)
                               .collect(Collectors.toList()))
        .setDescription("Type of the solver");

    /**
     * Option for setting a limit for the solver.
     */
    public static final Option<Integer> LIMIT_OPTION = Options.newOption("limit", Options.IntegerParser) //
            .setDescription("Maximum number of configurations to be generated.") //
            .setDefaultArgument("1");

    public IComputation<List<Assignment>> newAnalysis(
            OptionParser optionParser, IComputation<IFormula> formula) {
        int limit = optionParser.get(LIMIT_OPTION);
        return optionParser.get(SOLVER_TYPE).getSolution(formula.map(ComputeNNFFormula::new)
                .map(ComputeCNFFormula::new), limit);
    }

    @Override
    public Optional<String> getShortName() {
        return Optional.of("get-solution");
    }
}
